package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class KeepAliveS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int timeMillis;

    public KeepAliveS2CPacket() {
    }

    public KeepAliveS2CPacket(int i) {
        this.timeMillis = i;
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleKeepAlive(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.timeMillis = packetByteBuf.readVarInt();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.timeMillis);
    }

    @Environment(EnvType.CLIENT)
    public int getTimeMillis() {
        return this.timeMillis;
    }
}

