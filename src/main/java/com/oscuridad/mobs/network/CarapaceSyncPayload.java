package com.oscuridad.mobs.network;

import com.oscuridad.mobs.MobsOscuridad;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record CarapaceSyncPayload(boolean grabbed, float progress) implements CustomPayload {
    public static final Id<CarapaceSyncPayload> ID = new Id<>(MobsOscuridad.id("carapace_sync"));
    public static final PacketCodec<RegistryByteBuf, CarapaceSyncPayload> CODEC = PacketCodec.tuple(
        PacketCodecs.BOOLEAN, CarapaceSyncPayload::grabbed,
        PacketCodecs.FLOAT, CarapaceSyncPayload::progress,
        CarapaceSyncPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
