package com.oscuridad.mobs;

import com.oscuridad.mobs.network.ModNetworking;
import com.oscuridad.mobs.registry.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnLocationTypes;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.world.Heightmap;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MobsOscuridad implements ModInitializer {
    public static final String MOD_ID = "mobs-oscuridad";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModEffects.init();
        ModBlocks.init();
        ModItems.init();
        ModEntities.init();
        ModItemGroups.init();
        ModNetworking.registerCommon();
        ModEvents.init();
        LOGGER.info("Mobs de la Oscuridad inicializado.");
    }
}
