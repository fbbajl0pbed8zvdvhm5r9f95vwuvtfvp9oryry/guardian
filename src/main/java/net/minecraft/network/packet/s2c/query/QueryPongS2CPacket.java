package net.minecraft.network.packet.s2c.query;

import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientQueryPacketListener;
import net.minecraft.util.PacketByteBuf;

public class QueryPongS2CPacket implements Packet {
    private long startTime;

    public QueryPongS2CPacket() {
    }

    public QueryPongS2CPacket(long var1) {
        this.startTime = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.startTime = var1.readLong();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeLong(this.startTime);
    }

    public void apply(ClientQueryPacketListener var1) {
        var1.onPong(this);
    }
}

