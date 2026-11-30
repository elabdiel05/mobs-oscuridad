package com.oscuridad.mobs;

import com.oscuridad.mobs.network.ModNetworking;
import com.oscuridad.mobs.registry.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.*;
import net.minecraft.entity.*;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.Identifier;
import net.minecraft.world.Heightmap;
import org.slf4j.*;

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
        SpawnRestriction.register(ModEntities.SONIC_LARVA, SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, HostileEntity::canSpawnInDark);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), SpawnGroup.MONSTER, ModEntities.SONIC_LARVA, 18, 2, 4);
        LOGGER.info("Mobs de la Oscuridad inicializado.");
    }
}
