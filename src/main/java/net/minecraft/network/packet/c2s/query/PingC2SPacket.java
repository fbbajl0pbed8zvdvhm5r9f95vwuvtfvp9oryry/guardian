package net.minecraft.network.packet.c2s.query;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerQueryPacketHandler;

public class PingC2SPacket implements Packet<ServerQueryPacketHandler> {
    private long time;

    public PingC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PingC2SPacket(long l) {
        this.time = l;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.time = packetByteBuf.readLong();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeLong(this.time);
    }

    public void handle(ServerQueryPacketHandler serverQueryPacketHandler) {
        serverQueryPacketHandler.handlePing(this);
    }

    public long getTime() {
        return this.time;
    }
}

