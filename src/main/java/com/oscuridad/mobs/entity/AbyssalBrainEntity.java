package com.oscuridad.mobs.entity;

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

    public AbyssalBrainEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
    }

    public static DefaultAttributeContainer.Builder createBrainAttributes() {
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
            if (this.hasVehicle() && this.getVehicle() instanceof LivingEntity host) {
                if (!host.isAlive()) {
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
                    if (d < 9.0 && !p.hasPassengers()) {
                        Vec3d jump = p.getPos().add(0, 1.5, 0).subtract(this.getPos()).normalize().multiply(0.55);
                        this.setVelocity(jump.x, 0.42, jump.z);
                        if (d < 3.2) {
                            this.startRiding(p, true);
                        }
                    }
                }
            }
        }
    }

    @Override
    public boolean damage(ServerWorld world, DamageSource source, float amount) {
        if (this.hasVehicle() && source.getAttacker() == this.getVehicle()) {
            return super.damage(world, source, amount * 1.5f);
        }
        return super.damage(world, source, amount);
    }
}
