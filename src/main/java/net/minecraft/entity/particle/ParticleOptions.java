package net.minecraft.entity.particle;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.network.PacketByteBuf;

public interface ParticleOptions<T extends ParticleOptions> {
    ParticleType<T> getType();

    void write(PacketByteBuf packetByteBuf);

    String writeToString();

    interface Deserializer<T extends ParticleOptions> {
        T fromCommand(ParticleType<T> particleType, StringReader stringReader) throws CommandSyntaxException;

        T fromPacket(ParticleType<T> particleType, PacketByteBuf packetByteBuf);
    }
}

