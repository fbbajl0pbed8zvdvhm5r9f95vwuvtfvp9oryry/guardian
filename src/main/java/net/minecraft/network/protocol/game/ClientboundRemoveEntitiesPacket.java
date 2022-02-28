package net.minecraft.network.protocol.game;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ClientboundRemoveEntitiesPacket implements Packet<ClientGamePacketListener> {
    private final IntList entityIds;

    public ClientboundRemoveEntitiesPacket(IntList entityIds) {
        this.entityIds = new IntArrayList(entityIds);
    }

    public ClientboundRemoveEntitiesPacket(int... entityIds) {
        this.entityIds = new IntArrayList(entityIds);
    }

    public ClientboundRemoveEntitiesPacket(FriendlyByteBuf buffer) {
        this.entityIds = buffer.readIntIdList();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeIntIdList(this.entityIds);
    }

    /**
     * Passes this Packet on to the PacketListener for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleRemoveEntities(this);
    }

    public IntList getEntityIds() {
        return this.entityIds;
    }
}

