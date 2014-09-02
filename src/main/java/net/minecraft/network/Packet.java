package net.minecraft.network;

import net.minecraft.network.listener.PacketListener;
import net.minecraft.util.PacketByteBuf;

public interface Packet {
    void read(PacketByteBuf buf);

    void write(PacketByteBuf buf);

    void apply(PacketListener listener);
}

