package com.oscuridad.mobs.effect;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;

public class BleedingStatusEffect extends StatusEffect {
    public BleedingStatusEffect() {
        super(StatusEffectCategory.HARMFUL, 0x8B0000);
    }

    @Override
    public boolean canApplyUpdateEffect(int duration, int amplifier) {
        int interval = Math.max(20, 40 - (amplifier * 10));
        return duration % interval == 0;
    }

    @Override
    public boolean applyUpdateEffect(ServerWorld world, LivingEntity entity, int amplifier) {
        entity.damage(world, world.getDamageSources().magic(), 1.0f + amplifier);
        world.spawnParticles(
            ParticleTypes.FALLING_DRIPSTONE_LAVA,
            entity.getX(), entity.getBodyY(0.5), entity.getZ(),
            6, 0.25, 0.35, 0.25, 0.02
        );
        return true;
    }
}
