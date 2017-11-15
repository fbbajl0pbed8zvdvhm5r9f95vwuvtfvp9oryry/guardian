package net.minecraft.command.serdes;

import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.network.PacketByteBuf;

public interface ArgumentSerializer<T extends ArgumentType<?>> {
    void serialize(T argumentType, PacketByteBuf packetByteBuf);

    T deserialize(PacketByteBuf packetByteBuf);
}

