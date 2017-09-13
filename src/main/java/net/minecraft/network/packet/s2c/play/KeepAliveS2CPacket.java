package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class KeepAliveS2CPacket implements Packet<ClientPlayPacketHandler> {
    private long timeMillis;

    public KeepAliveS2CPacket() {
    }

    public KeepAliveS2CPacket(long l) {
        this.timeMillis = l;
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleKeepAlive(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.timeMillis = packetByteBuf.readLong();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeLong(this.timeMillis);
    }

    @Environment(EnvType.CLIENT)
    public long getTimeMillis() {
        return this.timeMillis;
    }
}

