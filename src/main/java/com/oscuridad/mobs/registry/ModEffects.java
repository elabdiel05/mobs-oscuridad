package com.oscuridad.mobs.registry;

import com.oscuridad.mobs.MobsOscuridad;
import com.oscuridad.mobs.effect.BleedingStatusEffect;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;

public final class ModEffects {
    public static final RegistryEntry<StatusEffect> BLEEDING = Registry.registerReference(
        Registries.STATUS_EFFECT,
        MobsOscuridad.id("bleeding"),
        new BleedingStatusEffect()
    );

    public static void init() {}
}
