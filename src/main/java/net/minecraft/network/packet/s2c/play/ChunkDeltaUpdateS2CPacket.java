package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2573;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.Chunk;

public class ChunkDeltaUpdateS2CPacket implements Packet {
    private ChunkPos pos;
    private class_2573[] field_11601;

    public ChunkDeltaUpdateS2CPacket() {
    }

    public ChunkDeltaUpdateS2CPacket(int var1, short[] var2, Chunk var3) {
        this.pos = new ChunkPos(var3.chunkX, var3.chunkZ);
        this.field_11601 = new class_2573[var1];

        for (int var4 = 0; var4 < this.field_11601.length; var4++) {
            this.field_11601[var4] = new class_2573(this, var2[var4], var3);
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.pos = new ChunkPos(var1.readInt(), var1.readInt());
        this.field_11601 = new class_2573[var1.readVarInt()];

        for (int var2 = 0; var2 < this.field_11601.length; var2++) {
            this.field_11601[var2] = new class_2573(this, var1.readShort(), (BlockState)Block.BLOCK_STATES.fromId(var1.readVarInt()));
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.pos.x);
        var1.writeInt(this.pos.z);
        var1.writeVarInt(this.field_11601.length);

        for (class_2573 var5 : this.field_11601) {
            var1.writeShort(var5.method_10650());
            var1.writeVarInt(Block.BLOCK_STATES.getId(var5.method_10651()));
        }
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onChunkDeltaUpdate(this);
    }

    @Environment(EnvType.CLIENT)
    public class_2573[] method_10647() {
        return this.field_11601;
    }
}

