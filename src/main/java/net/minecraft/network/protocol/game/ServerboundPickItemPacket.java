package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ServerboundPickItemPacket implements Packet<ServerGamePacketListener> {
    private final int slot;

    public ServerboundPickItemPacket(int slot) {
        this.slot = slot;
    }

    public ServerboundPickItemPacket(FriendlyByteBuf buffer) {
        this.slot = buffer.readVarInt();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.slot);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerGamePacketListener handler) {
        handler.handlePickItem(this);
    }

    public int getSlot() {
        return this.slot;
    }
}

