package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class KeepAliveC2SPacket implements Packet<ServerPlayPacketHandler> {
    private int timeMillis;

    public KeepAliveC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public KeepAliveC2SPacket(int i) {
        this.timeMillis = i;
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleKeepAlive(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.timeMillis = packetByteBuf.readVarInt();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.timeMillis);
    }

    public int getTimeMillis() {
        return this.timeMillis;
    }
}

