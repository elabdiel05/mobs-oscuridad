package com.oscuridad.mobs.network;

import com.oscuridad.mobs.entity.BoneCarapaceEntity;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;

public final class ModNetworking {
    public static void registerCommon() {
        PayloadTypeRegistry.playS2C().register(CarapaceSyncPayload.ID, CarapaceSyncPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(CarapaceMashPayload.ID, CarapaceMashPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(CarapaceMashPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            context.server().execute(() -> {
                player.getWorld().getEntitiesByClass(
                    BoneCarapaceEntity.class,
                    player.getBoundingBox().expand(3.0),
                    c -> c.isGrabbing(player)
                ).forEach(carapace -> carapace.onPlayerMashSpace(player));
            });
        });
    }
}
