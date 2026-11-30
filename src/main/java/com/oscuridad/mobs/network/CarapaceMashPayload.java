package com.oscuridad.mobs.network;

import com.oscuridad.mobs.MobsOscuridad;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record CarapaceMashPayload() implements CustomPayload {
    public static final Id<CarapaceMashPayload> ID = new Id<>(MobsOscuridad.id("carapace_mash"));
    public static final PacketCodec<RegistryByteBuf, CarapaceMashPayload> CODEC = PacketCodec.unit(new CarapaceMashPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
