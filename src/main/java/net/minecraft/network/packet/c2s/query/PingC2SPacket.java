package net.minecraft.network.packet.c2s.query;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerQueryPacketHandler;

public class PingC2SPacket extends Packet {
    private long time;

    public PingC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PingC2SPacket(long var1) {
        this.time = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.time = var1.readLong();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeLong(this.time);
    }

    public void handle(ServerQueryPacketHandler var1) {
        var1.handlePing(this);
    }

    @Override
    public boolean canBeHandledOffMainThread() {
        return true;
    }

    public long getTime() {
        return this.time;
    }
}

