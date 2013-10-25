package net.minecraft.network.packet.c2s.query;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerQueryPacketListener;
import net.minecraft.util.PacketByteBuf;

public class QueryPingC2SPacket extends Packet {
    private long startTime;

    public QueryPingC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public QueryPingC2SPacket(long var1) {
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

    public void apply(ServerQueryPacketListener var1) {
        var1.onPing(this);
    }

    @Override
    public boolean method_7533() {
        return true;
    }

    public long getStartTime() {
        return this.startTime;
    }
}

