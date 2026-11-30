package com.oscuridad.mobs.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class AbyssalBrainEntity extends HostileEntity {
    private int biteTicker = 0;
    private int jumpCooldown = 0;

    public AbyssalBrainEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.MAX_HEALTH, 14.0)
                .add(EntityAttributes.MOVEMENT_SPEED, 0.38)
                .add(EntityAttributes.ATTACK_DAMAGE, 2.0)
                .add(EntityAttributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new MeleeAttackGoal(this, 1.35, true));
        this.goalSelector.add(2, new WanderAroundFarGoal(this, 0.9));
        this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 12.0f));
        this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient) {
            if (jumpCooldown > 0) {
                jumpCooldown--;
            }

            if (this.hasVehicle() && this.getVehicle() instanceof LivingEntity host) {
                this.fallDistance = 0.0f;
                if (!host.isAlive() || (host instanceof PlayerEntity pl && (pl.isCreative() || pl.isSpectator()))) {
                    this.stopRiding();
                    return;
                }
                if (this.getWorld() instanceof ServerWorld sw && ++biteTicker >= 25) {
                    biteTicker = 0;
                    host.damage(sw, this.getDamageSources().mobAttack(this), 2.5f);
                }
            } else {
                LivingEntity target = this.getTarget();
                if (target instanceof PlayerEntity p && !p.isCreative() && !p.isSpectator()) {
                    double d = this.squaredDistanceTo(p);
                    if (d < 16.0 && !p.hasPassengers() && this.isOnGround() && jumpCooldown == 0) {
                        Vec3d jump = p.getEyePos().subtract(this.getPos()).normalize().multiply(0.65);
                        this.setVelocity(jump.x, 0.52, jump.z);
                        this.velocityDirty = true;
                        jumpCooldown = 25;
                    }
                    if (!p.hasPassengers() && this.getBoundingBox().expand(0.35).intersects(p.getBoundingBox())) {
                        this.startRiding(p, true);
                    }
                }
            }
        }
    }

    @Override
    public boolean tryAttack(ServerWorld world, Entity target) {
        if (target instanceof PlayerEntity p && !p.isCreative() && !p.isSpectator() && !p.hasPassengers() && !this.hasVehicle()) {
            this.startRiding(p, true);
            return true;
        }
        return super.tryAttack(world, target);
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
        return false;
    }

    @Override
    public boolean damage(ServerWorld world, DamageSource source, float amount) {
        if (this.hasVehicle() && source.getAttacker() == this.getVehicle()) {
            return super.damage(world, source, amount * 1.5f);
        }
        return super.damage(world, source, amount);
    }
}