package net.minecraft.network.packet;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.handler.PacketHandler;

public interface Packet {
    void read(PacketByteBuf packetByteBuf);

    void write(PacketByteBuf packetByteBuf);

    void handle(PacketHandler packetHandler);
}

