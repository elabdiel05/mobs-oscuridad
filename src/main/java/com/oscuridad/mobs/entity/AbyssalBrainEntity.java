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
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class AbyssalBrainEntity extends HostileEntity {
    private LivingEntity attachedHost = null;
    private int biteTicker = 0;
    private int jumpCooldown = 0;

    public AbyssalBrainEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.MAX_HEALTH, 14.0)
                .add(EntityAttributes.MOVEMENT_SPEED, 0.38)
                .add(EntityAttributes.ATTACK_DAMAGE, 4.0)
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

    private void attachTo(LivingEntity host) {
        this.attachedHost = host;
        this.biteTicker = 15;
        this.setNoGravity(true);
        this.getNavigation().stop();
    }

    private void releaseHost() {
        this.attachedHost = null;
        this.setNoGravity(false);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient) {
            if (jumpCooldown > 0) {
                jumpCooldown--;
            }

            if (this.attachedHost != null) {
                if (!this.attachedHost.isAlive() || this.attachedHost.isRemoved()
                        || (this.attachedHost instanceof PlayerEntity pl && (pl.isCreative() || pl.isSpectator()))
                        || this.attachedHost.getWorld() != this.getWorld()) {
                    this.releaseHost();
                    return;
                }

                this.fallDistance = 0.0f;
                this.setVelocity(Vec3d.ZERO);
                this.velocityDirty = true;
                Vec3d look = this.attachedHost.getRotationVec(1.0f);
                double hx = this.attachedHost.getX() + look.x * 0.25;
                double hy = this.attachedHost.getEyeY() - 0.2;
                double hz = this.attachedHost.getZ() + look.z * 0.25;
                this.refreshPositionAndAngles(hx, hy, hz, this.attachedHost.getYaw(), 0.0f);

                if (this.getWorld() instanceof ServerWorld sw && ++biteTicker >= 15) {
                    biteTicker = 0;
                    this.attachedHost.damage(sw, this.getDamageSources().mobAttack(this), 4.0f);
                    this.playSound(SoundEvents.ENTITY_GENERIC_EAT.value(), 0.9f, 0.6f);
                }
            } else {
                if (this.hasNoGravity()) {
                    this.setNoGravity(false);
                }
                LivingEntity target = this.getTarget();
                if (target instanceof PlayerEntity p && !p.isCreative() && !p.isSpectator()) {
                    double d = this.squaredDistanceTo(p);
                    if (d < 16.0 && this.isOnGround() && jumpCooldown == 0) {
                        Vec3d jump = p.getEyePos().subtract(this.getPos()).normalize().multiply(0.75);
                        this.setVelocity(jump.x, 0.55, jump.z);
                        this.velocityDirty = true;
                        jumpCooldown = 20;
                    }
                    if (this.getBoundingBox().expand(0.45).intersects(p.getBoundingBox())) {
                        this.attachTo(p);
                    }
                }
            }
        }
    }

    @Override
    public boolean tryAttack(ServerWorld world, Entity target) {
        if (target instanceof PlayerEntity p && !p.isCreative() && !p.isSpectator() && this.attachedHost == null) {
            this.attachTo(p);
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
        if (this.attachedHost != null && source.getAttacker() == this.attachedHost) {
            return super.damage(world, source, amount * 1.5f);
        }
        return super.damage(world, source, amount);
    }

    @Override
    public void onRemoved() {
        this.releaseHost();
        super.onRemoved();
    }
}