package com.oscuridad.mobs.registry;

import com.oscuridad.mobs.entity.AbyssalWardenEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Block;
import net.minecraft.entity.SpawnReason;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ModEvents {
    private static final Identifier SHRIEKER_ID = Identifier.of("bloques-duros-oscuridad", "abyssal_sculk_shrieker");
    private static final Map<UUID, Integer> SHRIEK_COUNT = new HashMap<>();
    private static final Map<UUID, Long> LAST_STEP_TICK = new HashMap<>();

    public static void init() {
        ServerTickEvents.END_WORLD_TICK.register(ModEvents::onWorldTick);
    }

    private static void onWorldTick(ServerWorld world) {
        if (world.getTime() % 10 != 0) return;
        if (!Registries.BLOCK.containsId(SHRIEKER_ID)) return;
        Block targetShrieker = Registries.BLOCK.get(SHRIEKER_ID);

        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator() || player.isCreative()) continue;
            BlockPos below = player.getBlockPos().down();
            BlockPos at = player.getBlockPos();
            boolean onShrieker = world.getBlockState(below).isOf(targetShrieker) || world.getBlockState(at).isOf(targetShrieker);
            if (!onShrieker) continue;

            UUID id = player.getUuid();
            long last = LAST_STEP_TICK.getOrDefault(id, -100L);
            if (world.getTime() - last < 50) continue; // Cooldown de 2.5s por activación
            LAST_STEP_TICK.put(id, world.getTime());

            int count = SHRIEK_COUNT.getOrDefault(id, 0) + 1;
            if (count >= 3) {
                SHRIEK_COUNT.put(id, 0);
                summonAbyssalWarden(world, player);
            } else {
                SHRIEK_COUNT.put(id, count);
                world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_WARDEN_NEARBY_CLOSER, SoundCategory.HOSTILE, 1.4f, 0.65f);
            }
        }
    }

    private static void summonAbyssalWarden(ServerWorld world, ServerPlayerEntity player) {
        BlockPos spawnPos = player.getBlockPos().add(world.random.nextBetween(-4, 4), 0, world.random.nextBetween(-4, 4));
        AbyssalWardenEntity warden = ModEntities.ABYSSAL_WARDEN.create(world, SpawnReason.TRIGGERED);
        if (warden != null) {
            warden.refreshPositionAndAngles(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, world.random.nextFloat() * 360f, 0);
            warden.setTarget(player);
            world.spawnEntity(warden);
            world.playSound(null, spawnPos, SoundEvents.ENTITY_WARDEN_EMERGE, SoundCategory.HOSTILE, 2.0f, 0.7f);
            world.spawnParticles(ParticleTypes.SCULK_SOUL, spawnPos.getX() + 0.5, spawnPos.getY() + 1.0, spawnPos.getZ() + 0.5, 45, 1.0, 1.2, 1.0, 0.08);
        }
    }
}
