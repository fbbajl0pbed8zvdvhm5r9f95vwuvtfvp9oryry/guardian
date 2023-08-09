package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public record ServerboundChunkBatchReceivedPacket(float desiredChunksPerTick) implements Packet<ServerGamePacketListener> {
    public ServerboundChunkBatchReceivedPacket(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readFloat());
    }

    public ServerboundChunkBatchReceivedPacket(float f) {
        this.desiredChunksPerTick = f;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeFloat(this.desiredChunksPerTick);
    }

    public void handle(ServerGamePacketListener serverGamePacketListener) {
        serverGamePacketListener.handleChunkBatchReceived(this);
    }

    public float desiredChunksPerTick() {
        return this.desiredChunksPerTick;
    }
}

