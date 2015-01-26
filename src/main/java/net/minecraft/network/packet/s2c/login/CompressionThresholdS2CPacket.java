package net.minecraft.network.packet.s2c.login;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientLoginPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class CompressionThresholdS2CPacket implements Packet<ClientLoginPacketHandler> {
    private int compressionThreshold;

    public CompressionThresholdS2CPacket() {
    }

    public CompressionThresholdS2CPacket(int i) {
        this.compressionThreshold = i;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.compressionThreshold = packetByteBuf.readVarInt();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.compressionThreshold);
    }

    public void handle(ClientLoginPacketHandler clientLoginPacketHandler) {
        clientLoginPacketHandler.handleCompressionThreshold(this);
    }

    @Environment(EnvType.CLIENT)
    public int getCompressionThreshold() {
        return this.compressionThreshold;
    }
}

