package net.minecraft.network.packet.s2c.query;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientQueryPacketListener;
import net.minecraft.util.PacketByteBuf;

public class QueryPongS2CPacket extends Packet {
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

    @Override
    public boolean method_7533() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public long method_8065() {
        return this.startTime;
    }
}

