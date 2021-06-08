package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ClientboundRemoveEntityPacket implements Packet<ClientGamePacketListener> {
    private final int entityId;

    public ClientboundRemoveEntityPacket(int entityId) {
        this.entityId = entityId;
    }

    public ClientboundRemoveEntityPacket(FriendlyByteBuf buffer) {
        this.entityId = buffer.readVarInt();
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.entityId);
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handleRemoveEntity(this);
    }

    public int getEntityId() {
        return this.entityId;
    }
}

