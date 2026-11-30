package com.oscuridad.mobs.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class AbyssalWardenEntity extends WardenEntity {
    private int sonicCooldown = 0;

    public AbyssalWardenEntity(EntityType<? extends WardenEntity> entityType, World world) {
        super(entityType, world);
        this.setNoGravity(false);
    }

    public static DefaultAttributeContainer.Builder createAbyssalAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.MAX_HEALTH, 500.0)
                .add(EntityAttributes.MOVEMENT_SPEED, 0.34)
                .add(EntityAttributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(EntityAttributes.ATTACK_DAMAGE, 32.0)
                .add(EntityAttributes.ATTACK_KNOCKBACK, 1.8)
                .add(EntityAttributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new MeleeAttackGoal(this, 1.15, true));
        this.goalSelector.add(2, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 16.0f));
        this.goalSelector.add(4, new LookAroundGoal(this));

        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public boolean tryAttack(ServerWorld world, Entity target) {
        this.swingHand(Hand.MAIN_HAND);
        return super.tryAttack(world, target);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient) {
            if (this.getVelocity().y > 0.05 && !this.isOnGround() && this.fallDistance == 0) {
                this.setVelocity(this.getVelocity().x, -0.25, this.getVelocity().z);
            }
            if (sonicCooldown > 0) sonicCooldown--;
            LivingEntity target = this.getTarget();
            if (target != null && target.isAlive() && sonicCooldown <= 0) {
                double dist = this.squaredDistanceTo(target);
                if (dist > 16.0 && dist < 256.0 && this.getWorld() instanceof ServerWorld sw) {
                    sonicCooldown = 75;
                    this.swingHand(Hand.MAIN_HAND);
                    Vec3d start = this.getPos().add(0, 1.6, 0);
                    Vec3d end = target.getPos().add(0, 1.0, 0);
                    Vec3d diff = end.subtract(start);
                    int steps = (int) (diff.length() * 2);
                    for (int i = 1; i <= steps; i++) {
                        Vec3d p = start.add(diff.multiply((double) i / steps));
                        sw.spawnParticles(ParticleTypes.SONIC_BOOM, p.x, p.y, p.z, 1, 0, 0, 0, 0);
                    }
                    this.playSound(SoundEvents.ENTITY_WARDEN_SONIC_BOOM, 3.0f, 0.8f);
                    target.damage(sw, this.getDamageSources().sonicBoom(this), 14.0f);
                }
            }
        }
    }
}
