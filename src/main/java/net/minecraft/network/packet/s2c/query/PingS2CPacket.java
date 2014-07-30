package net.minecraft.network.packet.s2c.query;

import net.minecraft.client.network.handler.ClientQueryPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class PingS2CPacket implements Packet {
    private long time;

    public PingS2CPacket() {
    }

    public PingS2CPacket(long var1) {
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

    public void handle(ClientQueryPacketHandler var1) {
        var1.handlePing(this);
    }
}

