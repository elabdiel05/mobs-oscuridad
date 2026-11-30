package com.oscuridad.mobs;

import com.oscuridad.mobs.registry.ModEntities;
import com.oscuridad.mobs.registry.ModEvents;
import com.oscuridad.mobs.registry.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnLocationTypes;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.world.Heightmap;

public class MobsOscuridad implements ModInitializer {
    @Override
    public void onInitialize() {
        ModItems.init();
        ModEntities.init();
        ModEvents.init();

        SpawnRestriction.register(
                ModEntities.SONIC_LARVA,
                SpawnLocationTypes.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                HostileEntity::canSpawnInDark
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.foundInOverworld(),
                SpawnGroup.MONSTER,
                ModEntities.SONIC_LARVA,
                18, 2, 4
        );
    }
}
