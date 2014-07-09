package net.minecraft.network.packet.s2c.login;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientLoginPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class CompressionThresholdS2CPacket implements Packet {
    private int compressionThreshold;

    public CompressionThresholdS2CPacket() {
    }

    public CompressionThresholdS2CPacket(int var1) {
        this.compressionThreshold = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.compressionThreshold = var1.readVarInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.compressionThreshold);
    }

    public void handle(ClientLoginPacketHandler var1) {
        var1.handleCompressionThreshold(this);
    }

    @Environment(EnvType.CLIENT)
    public int getCompressionThreshold() {
        return this.compressionThreshold;
    }
}

