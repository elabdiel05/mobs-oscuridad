package com.oscuridad.mobs.entity;

import com.oscuridad.mobs.network.CarapaceSyncPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.UUID;

public class BoneCarapaceEntity extends HostileEntity {
    private UUID grabbedPlayerId = null;
    private float escapeProgress = 0.0f;
    private int grabCooldown = 0;
    private int drainTimer = 0;

    public BoneCarapaceEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 10;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
            .add(EntityAttributes.MAX_HEALTH, 24.0)
            .add(EntityAttributes.MOVEMENT_SPEED, 0.34)
            .add(EntityAttributes.ATTACK_DAMAGE, 4.0)
            .add(EntityAttributes.ARMOR, 6.0)
            .add(EntityAttributes.FOLLOW_RANGE, 22.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new MeleeAttackGoal(this, 1.25, false));
        this.goalSelector.add(2, new WanderAroundFarGoal(this, 0.9));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    public boolean isGrabbing(PlayerEntity player) {
        return grabbedPlayerId != null && grabbedPlayerId.equals(player.getUuid());
    }

    @Override
    public boolean tryAttack(ServerWorld world, Entity target) {
        boolean hit = super.tryAttack(world, target);
        if (hit && target instanceof ServerPlayerEntity player && grabbedPlayerId == null && grabCooldown <= 0) {
            grabbedPlayerId = player.getUuid();
            escapeProgress = 0.0f;
            drainTimer = 0;
            this.playSound(SoundEvents.ENTITY_SPIDER_STEP, 1.4f, 0.5f);
            ServerPlayNetworking.send(player, new CarapaceSyncPayload(true, escapeProgress));
        }
        return hit;
    }

    public void onPlayerMashSpace(ServerPlayerEntity player) {
        if (!isGrabbing(player)) return;
        escapeProgress = Math.min(1.0f, escapeProgress + 0.13f);
        if (escapeProgress >= 1.0f) {
            releasePlayer(player, true);
        } else {
            ServerPlayNetworking.send(player, new CarapaceSyncPayload(true, escapeProgress));
        }
    }

    private void releasePlayer(ServerPlayerEntity player, boolean escaped) {
        grabbedPlayerId = null;
        escapeProgress = 0.0f;
        grabCooldown = 200; // 10 segundos antes de volver a agarrar
        ServerPlayNetworking.send(player, new CarapaceSyncPayload(false, 0.0f));
        if (escaped && this.getWorld() instanceof ServerWorld sw) {
            Vec3d push = this.getPos().subtract(player.getPos()).normalize().multiply(0.9);
            this.addVelocity(push.x, 0.35, push.z);
            this.damage(sw, sw.getDamageSources().playerAttack(player), 8.0f);
            this.playSound(SoundEvents.ENTITY_ITEM_BREAK.value(), 1.2f, 0.8f);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) return;
        ServerWorld sw = (ServerWorld) this.getWorld();

        if (grabCooldown > 0) grabCooldown--;

        if (grabbedPlayerId != null) {
            PlayerEntity p = sw.getPlayerByUuid(grabbedPlayerId);
            if (!(p instanceof ServerPlayerEntity player) || !player.isAlive() || this.squaredDistanceTo(player) > 16.0) {
                if (p instanceof ServerPlayerEntity sp) releasePlayer(sp, false);
                else grabbedPlayerId = null;
                return;
            }
            // Inmovilizar al jugador y mantener el caparazón pegado
            this.refreshPositionAndAngles(player.getX(), player.getY() + 0.3, player.getZ(), player.getYaw(), 0);
            player.setVelocity(0, Math.min(0, player.getVelocity().y), 0);
            player.velocityModified = true;
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 10, 10, false, false));

            if (++drainTimer >= 30) {
                drainTimer = 0;
                player.damage(sw, sw.getDamageSources().mobAttack(this), 1.5f);
            }
            if (this.age % 5 == 0) {
                ServerPlayNetworking.send(player, new CarapaceSyncPayload(true, escapeProgress));
            }
        }
    }

    @Override
    public void onDeath(net.minecraft.entity.damage.DamageSource source) {
        if (grabbedPlayerId != null && this.getWorld() instanceof ServerWorld sw) {
            PlayerEntity p = sw.getPlayerByUuid(grabbedPlayerId);
            if (p instanceof ServerPlayerEntity sp) {
                ServerPlayNetworking.send(sp, new CarapaceSyncPayload(false, 0.0f));
            }
        }
        super.onDeath(source);
    }
}
