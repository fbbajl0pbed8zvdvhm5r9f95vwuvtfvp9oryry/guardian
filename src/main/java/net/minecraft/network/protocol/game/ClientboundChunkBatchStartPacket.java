package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public final class ClientboundChunkBatchStartPacket extends Record implements Packet<ClientGamePacketListener> {
    public ClientboundChunkBatchStartPacket(FriendlyByteBuf friendlyByteBuf) {
        this();
    }

    public ClientboundChunkBatchStartPacket() {
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handleChunkBatchStart(this);
    }

    public final String toString() {
        return this.toString<invokedynamic>(this);
    }

    public final int hashCode() {
        return this.hashCode<invokedynamic>(this);
    }

    public final boolean equals(Object object) {
        return this.equals<invokedynamic>(this, object);
    }
}

