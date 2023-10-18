package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public record ServerboundContainerSlotStateChangedPacket(int slotId, int containerId, boolean newState) implements Packet<ServerGamePacketListener> {
    public ServerboundContainerSlotStateChangedPacket(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readVarInt(), friendlyByteBuf.readVarInt(), friendlyByteBuf.readBoolean());
    }

    public ServerboundContainerSlotStateChangedPacket(int i, int j, boolean bl) {
        this.slotId = i;
        this.containerId = j;
        this.newState = bl;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeVarInt(this.slotId);
        friendlyByteBuf.writeVarInt(this.containerId);
        friendlyByteBuf.writeBoolean(this.newState);
    }

    public void handle(ServerGamePacketListener serverGamePacketListener) {
        serverGamePacketListener.handleContainerSlotStateChanged(this);
    }

    public int slotId() {
        return this.slotId;
    }

    public int containerId() {
        return this.containerId;
    }

    public boolean newState() {
        return this.newState;
    }
}

