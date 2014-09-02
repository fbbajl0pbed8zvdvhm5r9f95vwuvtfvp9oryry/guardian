package net.minecraft.network.packet.c2s.play;

import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class HandSwingC2SPacket implements Packet {
    @Override
    public void read(PacketByteBuf var1) {
    }

    @Override
    public void write(PacketByteBuf var1) {
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onHandSwing(this);
    }
}

