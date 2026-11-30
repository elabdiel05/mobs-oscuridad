package com.oscuridad.mobs.registry;

import com.oscuridad.mobs.MobsOscuridad;
import com.oscuridad.mobs.entity.*;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public final class ModEntities {
    public static final EntityType<AbyssalWardenEntity> ABYSSAL_WARDEN = register(
        "abyssal_warden",
        EntityType.Builder.create(AbyssalWardenEntity::new, SpawnGroup.MONSTER).dimensions(0.95f, 2.7f)
    );

    public static final EntityType<SonicLarvaEntity> SONIC_LARVA = register(
        "sonic_larva",
        EntityType.Builder.create(SonicLarvaEntity::new, SpawnGroup.MONSTER).dimensions(0.55f, 0.35f)
    );

    public static final EntityType<ArteryEntity> ARTERY = register(
        "artery",
        EntityType.Builder.create(ArteryEntity::new, SpawnGroup.MONSTER).dimensions(0.75f, 0.4f)
    );

    public static final EntityType<AbyssalBrainEntity> ABYSSAL_BRAIN = register(
        "abyssal_brain",
        EntityType.Builder.create(AbyssalBrainEntity::new, SpawnGroup.MONSTER).dimensions(0.65f, 0.65f)
    );

    public static final EntityType<AbyssalWatcherEntity> ABYSSAL_WATCHER = register(
        "abyssal_watcher",
        EntityType.Builder.create(AbyssalWatcherEntity::new, SpawnGroup.MONSTER).dimensions(0.85f, 0.85f)
    );

    public static final EntityType<BoneCarapaceEntity> BONE_CARAPACE = register(
        "bone_carapace",
        EntityType.Builder.create(BoneCarapaceEntity::new, SpawnGroup.MONSTER).dimensions(0.85f, 0.55f)
    );

    public static final EntityType<WatcherBeamEntity> WATCHER_BEAM = register(
        "watcher_beam",
        EntityType.Builder.<WatcherBeamEntity>create(WatcherBeamEntity::new, SpawnGroup.MISC).dimensions(0.35f, 0.35f).maxTrackingRange(4).trackingTickInterval(10)
    );

    private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
        Identifier id = MobsOscuridad.id(name);
        RegistryKey<EntityType<?>> key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, id);
        return Registry.register(Registries.ENTITY_TYPE, key, builder.build(key));
    }

    public static void init() {
        FabricDefaultAttributeRegistry.register(ABYSSAL_WARDEN, AbyssalWardenEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(SONIC_LARVA, SonicLarvaEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ARTERY, ArteryEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ABYSSAL_BRAIN, AbyssalBrainEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ABYSSAL_WATCHER, AbyssalWatcherEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(BONE_CARAPACE, BoneCarapaceEntity.createAttributes());
        ModItems.registerSpawnEggs();
    }
}
