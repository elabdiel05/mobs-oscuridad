package com.oscuridad.mobs.entity;

import com.oscuridad.mobs.registry.ModEntities;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.thrown.ThrownEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

public class WatcherBeamEntity extends ThrownEntity {
    public WatcherBeamEntity(EntityType<? extends ThrownEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    public WatcherBeamEntity(World world, LivingEntity owner) {
        super(ModEntities.WATCHER_BEAM, owner.getX(), owner.getEyeY() - 0.1, owner.getZ(), world);
        this.setOwner(owner);
        this.setNoGravity(true);
    }

    @Override
    protected void initDataTracker(net.minecraft.entity.data.DataTracker.Builder builder) {}

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld() instanceof ServerWorld sw) {
            sw.spawnParticles(ParticleTypes.WITCH, this.getX(), this.getY(), this.getZ(), 2, 0.05, 0.05, 0.05, 0);
        }
        if (this.age > 60) this.discard();
    }

    @Override
    protected void onEntityHit(EntityHitResult hit) {
        super.onEntityHit(hit);
        if (!this.getWorld().isClient && hit.getEntity() instanceof LivingEntity target && target != this.getOwner()) {
            ServerWorld sw = (ServerWorld) this.getWorld();
            target.damage(sw, sw.getDamageSources().magic(), 4.0f);
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.LEVITATION, 80, 0));
            this.discard();
        }
    }

    @Override
    protected void onCollision(HitResult hit) {
        super.onCollision(hit);
        if (!this.getWorld().isClient) this.discard();
    }
}
