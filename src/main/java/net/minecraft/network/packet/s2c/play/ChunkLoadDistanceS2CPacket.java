package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class ChunkLoadDistanceS2CPacket implements Packet {
    private int distance;

    @Override
    public void read(PacketByteBuf var1) {
        this.distance = var1.readVarInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.distance);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onChunkLoadDistance(this);
    }

    @Environment(EnvType.CLIENT)
    public int getDistance() {
        return this.distance;
    }
}

