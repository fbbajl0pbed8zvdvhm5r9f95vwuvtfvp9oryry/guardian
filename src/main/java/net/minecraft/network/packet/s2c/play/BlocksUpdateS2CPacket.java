package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;

public class BlocksUpdateS2CPacket implements Packet<ClientPlayPacketHandler> {
    private ChunkPos chunkPos;
    private BlocksUpdateS2CPacket.BlockUpdate[] updates;

    public BlocksUpdateS2CPacket() {
    }

    public BlocksUpdateS2CPacket(int i, short[] ss, WorldChunk worldChunk) {
        this.chunkPos = new ChunkPos(worldChunk.chunkX, worldChunk.chunkZ);
        this.updates = new BlocksUpdateS2CPacket.BlockUpdate[i];

        for (int j = 0; j < this.updates.length; j++) {
            this.updates[j] = new BlocksUpdateS2CPacket.BlockUpdate(ss[j], worldChunk);
        }
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.chunkPos = new ChunkPos(packetByteBuf.readInt(), packetByteBuf.readInt());
        this.updates = new BlocksUpdateS2CPacket.BlockUpdate[packetByteBuf.readVarInt()];

        for (int i = 0; i < this.updates.length; i++) {
            this.updates[i] = new BlocksUpdateS2CPacket.BlockUpdate(packetByteBuf.readShort(), Block.STATE_REGISTRY.get(packetByteBuf.readVarInt()));
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeInt(this.chunkPos.x);
        packetByteBuf.writeInt(this.chunkPos.z);
        packetByteBuf.writeVarInt(this.updates.length);

        for (BlocksUpdateS2CPacket.BlockUpdate blockUpdate : this.updates) {
            packetByteBuf.writeShort(blockUpdate.getPosition());
            packetByteBuf.writeVarInt(Block.STATE_REGISTRY.getId(blockUpdate.getBlockState()));
        }
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleBlocksUpdate(this);
    }

    @Environment(EnvType.CLIENT)
    public BlocksUpdateS2CPacket.BlockUpdate[] getUpdates() {
        return this.updates;
    }

    public class BlockUpdate {
        private final short position;
        private final BlockState state;

        public BlockUpdate(short s, BlockState blockState) {
            this.position = s;
            this.state = blockState;
        }

        public BlockUpdate(short s, WorldChunk worldChunk) {
            this.position = s;
            this.state = worldChunk.getBlockState(this.getBlockPos());
        }

        public BlockPos getBlockPos() {
            return new BlockPos(BlocksUpdateS2CPacket.this.chunkPos.getBlockPos(this.position >> 12 & 15, this.position & 255, this.position >> 8 & 15));
        }

        public short getPosition() {
            return this.position;
        }

        public BlockState getBlockState() {
            return this.state;
        }
    }
}

