package com.oscuridad.mobs.entity;

import com.oscuridad.mobs.registry.ModEntities;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class AbyssalWardenEntity extends HostileEntity {
    private int sonicCooldown = 80;
    private int summonCooldown = 160;

    public AbyssalWardenEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 40;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
            .add(EntityAttributes.MAX_HEALTH, 135.0)
            .add(EntityAttributes.MOVEMENT_SPEED, 0.27)
            .add(EntityAttributes.ATTACK_DAMAGE, 14.0)
            .add(EntityAttributes.KNOCKBACK_RESISTANCE, 0.85)
            .add(EntityAttributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new MeleeAttackGoal(this, 1.15, false));
        this.goalSelector.add(2, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 16.0f));
        this.goalSelector.add(4, new LookAroundGoal(this));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) return;
        ServerWorld sw = (ServerWorld) this.getWorld();
        LivingEntity target = this.getTarget();

        if (target != null && target.isAlive()) {
            double distSq = this.squaredDistanceTo(target);
            if (--sonicCooldown <= 0 && distSq > 16.0 && distSq < 256.0) {
                sonicCooldown = 110;
                fireSonicBoom(sw, target);
            }
            if (--summonCooldown <= 0 && distSq < 300.0) {
                summonCooldown = 260;
                summonLarvae(sw, target);
            }
        }
    }

    private void fireSonicBoom(ServerWorld world, LivingEntity target) {
        Vec3d start = this.getPos().add(0, 1.6, 0);
        Vec3d end = target.getPos().add(0, target.getHeight() * 0.5, 0);
        Vec3d diff = end.subtract(start);
        int steps = (int) Math.max(8, diff.length() * 2);
        Vec3d step = diff.multiply(1.0 / steps);

        for (int i = 1; i <= steps; i++) {
            Vec3d p = start.add(step.multiply(i));
            world.spawnParticles(ParticleTypes.SONIC_BOOM, p.x, p.y, p.z, 1, 0, 0, 0, 0);
            world.spawnParticles(ParticleTypes.SCULK_SOUL, p.x, p.y, p.z, 2, 0.1, 0.1, 0.1, 0.01);
        }

        this.playSound(SoundEvents.ENTITY_WARDEN_SONIC_BOOM, 1.8f, 0.7f);
        target.damage(world, world.getDamageSources().sonicBoom(this), 8.0f);
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 160, 0));
    }

    private void summonLarvae(ServerWorld world, LivingEntity target) {
        this.playSound(SoundEvents.ENTITY_WARDEN_ROAR, 1.6f, 0.65f);
        for (int i = 0; i < 3; i++) {
            SonicLarvaEntity larva = ModEntities.SONIC_LARVA.create(world, SpawnReason.REINFORCEMENT);
            if (larva != null) {
                larva.refreshPositionAndAngles(
                    this.getX() + (world.random.nextDouble() - 0.5) * 2.5,
                    this.getY() + 0.2,
                    this.getZ() + (world.random.nextDouble() - 0.5) * 2.5,
                    world.random.nextFloat() * 360f, 0
                );
                larva.setTarget(target);
                world.spawnEntity(larva);
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.ENTITY_WARDEN_AMBIENT; }
    @Override
    protected SoundEvent getHurtSound(net.minecraft.entity.damage.DamageSource source) { return SoundEvents.ENTITY_WARDEN_HURT; }
    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.ENTITY_WARDEN_DEATH; }
}
