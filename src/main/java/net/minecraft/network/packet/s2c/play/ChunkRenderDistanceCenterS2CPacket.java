package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class ChunkRenderDistanceCenterS2CPacket implements Packet {
    private int chunkX;
    private int chunkZ;

    public ChunkRenderDistanceCenterS2CPacket() {
    }

    public ChunkRenderDistanceCenterS2CPacket(int var1, int var2) {
        this.chunkX = var1;
        this.chunkZ = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.chunkX = var1.readVarInt();
        this.chunkZ = var1.readVarInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.chunkX);
        var1.writeVarInt(this.chunkZ);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onChunkRenderDistanceCenter(this);
    }

    @Environment(EnvType.CLIENT)
    public int getChunkX() {
        return this.chunkX;
    }

    @Environment(EnvType.CLIENT)
    public int getChunkZ() {
        return this.chunkZ;
    }
}

