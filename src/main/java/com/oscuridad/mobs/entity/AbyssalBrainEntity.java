package com.oscuridad.mobs.entity;

import com.oscuridad.mobs.registry.ModItems;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class AbyssalBrainEntity extends HostileEntity {
    private int latchDamageTimer = 0;

    public AbyssalBrainEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 10;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
            .add(EntityAttributes.MAX_HEALTH, 22.0)
            .add(EntityAttributes.MOVEMENT_SPEED, 0.34)
            .add(EntityAttributes.ATTACK_DAMAGE, 3.0)
            .add(EntityAttributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new PounceAtTargetGoal(this, 0.45f));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.25, false));
        this.goalSelector.add(3, new WanderAroundFarGoal(this, 1.0));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public boolean tryAttack(ServerWorld world, Entity target) {
        boolean hit = super.tryAttack(world, target);
        if (hit && target instanceof PlayerEntity player && !this.hasVehicle() && !player.hasPassengers()) {
            this.startRiding(player, true);
            this.playSound(SoundEvents.ENTITY_SLIME_ATTACK, 1.2f, 0.7f);
        }
        return hit;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) return;
        ServerWorld sw = (ServerWorld) this.getWorld();

        if (this.getVehicle() instanceof PlayerEntity host) {
            if (!host.isAlive() || host.isSpectator()) {
                this.stopRiding();
                return;
            }
            this.setYaw(host.getYaw());
            latchDamageTimer++;
            if (latchDamageTimer >= 50) {
                latchDamageTimer = 0;
                host.damage(sw, sw.getDamageSources().mobAttack(this), 1.5f);
                host.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 80, 0, false, false));
            }

            // Asfixia si el jugador mete la cabeza en bloque sólido o agua, o quema si entra en lava
            BlockPos headPos = BlockPos.ofFloored(host.getX(), host.getEyeY() + 0.35, host.getZ());
            boolean suffocating = sw.getBlockState(headPos).shouldSuffocate(sw, headPos) || host.isSubmergedInWater();
            if (suffocating && this.age % 15 == 0) {
                this.damage(sw, sw.getDamageSources().inWall(), 4.0f);
            }
            if (host.isInLava() && this.age % 10 == 0) {
                this.damage(sw, sw.getDamageSources().lava(), 6.0f);
            }
        }
    }

    @Override
    public Vec3d getVehicleAttachmentPos(Entity vehicle) {
        return new Vec3d(0.0, 0.15, 0.0);
    }

    @Override
    public boolean isInvulnerableTo(ServerWorld world, DamageSource source) {
        // El jugador huésped no puede golpearlo ni quitarlo directamente
        if (this.getVehicle() != null && source.getAttacker() == this.getVehicle()) {
            return true;
        }
        return super.isInvulnerableTo(world, source);
    }

    @Override
    protected void dropLoot(ServerWorld world, DamageSource damageSource, boolean causedByPlayer) {
        super.dropLoot(world, damageSource, causedByPlayer);
        int lootingLevel = 0;
        if (damageSource.getAttacker() instanceof PlayerEntity killer) {
            var looting = world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).getOptional(Enchantments.LOOTING);
            if (looting.isPresent()) {
                lootingLevel = EnchantmentHelper.getLevel(looting.get(), killer.getMainHandStack());
            }
        }
        float chance = 0.18f + (lootingLevel * 0.06f);
        if (world.random.nextFloat() < chance) {
            this.dropStack(world, new ItemStack(ModItems.BRAIN_ITEM));
        }
    }
}
