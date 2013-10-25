package net.minecraft.network.packet.c2s.query;

import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerQueryPacketListener;
import net.minecraft.util.PacketByteBuf;

public class QueryRequestC2SPacket extends Packet {
    @Override
    public void read(PacketByteBuf var1) {
    }

    @Override
    public void write(PacketByteBuf var1) {
    }

    public void apply(ServerQueryPacketListener var1) {
        var1.onRequest(this);
    }

    @Override
    public boolean method_7533() {
        return true;
    }
}

