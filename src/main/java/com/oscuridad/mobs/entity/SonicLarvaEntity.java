package com.oscuridad.mobs.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

public class SonicLarvaEntity extends HostileEntity {
    private int shriekCooldown = 0;

    public SonicLarvaEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.MAX_HEALTH, 12.0)
                .add(EntityAttributes.MOVEMENT_SPEED, 0.36)
                .add(EntityAttributes.ATTACK_DAMAGE, 3.0)
                .add(EntityAttributes.FOLLOW_RANGE, 20.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new MeleeAttackGoal(this, 1.25, true));
        this.goalSelector.add(2, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 10.0f));
        this.targetSelector.add(1, new RevengeGoal(this).setGroupRevenge());
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient) {
            if (shriekCooldown > 0) shriekCooldown--;
            LivingEntity target = this.getTarget();
            if (target != null && shriekCooldown <= 0 && this.squaredDistanceTo(target) < 64.0) {
                shriekCooldown = 100;
                this.playSound(SoundEvents.ENTITY_SILVERFISH_AMBIENT, 1.4f, 0.55f);
                if (this.getWorld() instanceof ServerWorld sw) {
                    sw.spawnParticles(ParticleTypes.SCULK_SOUL, this.getX(), this.getY() + 0.4, this.getZ(), 8, 0.25, 0.25, 0.25, 0.03);
                    // Atrae a otras larvas cercanas al objetivo
                    sw.getEntitiesByClass(SonicLarvaEntity.class, this.getBoundingBox().expand(20.0), l -> l != this)
                            .forEach(l -> l.setTarget(target));
                }
            }
        }
    }
}
