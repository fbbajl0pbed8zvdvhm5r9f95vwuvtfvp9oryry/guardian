package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.level.ChunkPos;

public record ClientboundForgetLevelChunkPacket(ChunkPos pos) implements Packet<ClientGamePacketListener> {
    public ClientboundForgetLevelChunkPacket(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readChunkPos());
    }

    public ClientboundForgetLevelChunkPacket(ChunkPos chunkPos) {
        this.pos = chunkPos;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeChunkPos(this.pos);
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handleForgetLevelChunk(this);
    }

    public ChunkPos pos() {
        return this.pos;
    }
}

