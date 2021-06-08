package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ServerboundSetCarriedItemPacket implements Packet<ServerGamePacketListener> {
    private final int slot;

    public ServerboundSetCarriedItemPacket(int slot) {
        this.slot = slot;
    }

    public ServerboundSetCarriedItemPacket(FriendlyByteBuf buffer) {
        this.slot = buffer.readShort();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeShort(this.slot);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerGamePacketListener handler) {
        handler.handleSetCarriedItem(this);
    }

    public int getSlot() {
        return this.slot;
    }
}

