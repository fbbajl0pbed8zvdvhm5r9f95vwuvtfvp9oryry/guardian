package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;

public class BlocksUpdateS2CPacket implements Packet {
    private ChunkPos chunkPos;
    private BlocksUpdateS2CPacket__BlockUpdate[] updates;

    public BlocksUpdateS2CPacket() {
    }

    public BlocksUpdateS2CPacket(int var1, short[] var2, WorldChunk var3) {
        this.chunkPos = new ChunkPos(var3.chunkX, var3.chunkZ);
        this.updates = new BlocksUpdateS2CPacket__BlockUpdate[var1];

        for (int var4 = 0; var4 < this.updates.length; var4++) {
            this.updates[var4] = new BlocksUpdateS2CPacket__BlockUpdate(this, var2[var4], var3);
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.chunkPos = new ChunkPos(var1.readInt(), var1.readInt());
        this.updates = new BlocksUpdateS2CPacket__BlockUpdate[var1.readVarInt()];

        for (int var2 = 0; var2 < this.updates.length; var2++) {
            this.updates[var2] = new BlocksUpdateS2CPacket__BlockUpdate(this, var1.readShort(), (BlockState)Block.STATE_REGISTRY.get(var1.readVarInt()));
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.chunkPos.x);
        var1.writeInt(this.chunkPos.z);
        var1.writeVarInt(this.updates.length);

        for (BlocksUpdateS2CPacket__BlockUpdate var5 : this.updates) {
            var1.writeShort(var5.getPosition());
            var1.writeVarInt(Block.STATE_REGISTRY.getId(var5.getBlockState()));
        }
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleBlocksUpdate(this);
    }

    @Environment(EnvType.CLIENT)
    public BlocksUpdateS2CPacket__BlockUpdate[] getUpdates() {
        return this.updates;
    }
}

