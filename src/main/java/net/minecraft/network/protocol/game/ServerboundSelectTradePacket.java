package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ServerboundSelectTradePacket implements Packet<ServerGamePacketListener> {
    private final int item;

    public ServerboundSelectTradePacket(int item) {
        this.item = item;
    }

    public ServerboundSelectTradePacket(FriendlyByteBuf buffer) {
        this.item = buffer.readVarInt();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.item);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerGamePacketListener handler) {
        handler.handleSelectTrade(this);
    }

    public int getItem() {
        return this.item;
    }
}

