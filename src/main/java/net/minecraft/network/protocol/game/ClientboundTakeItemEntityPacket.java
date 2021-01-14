package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ClientboundTakeItemEntityPacket implements Packet<ClientGamePacketListener> {
    private int itemId;
    private int playerId;
    private int amount;

    public ClientboundTakeItemEntityPacket() {
    }

    public ClientboundTakeItemEntityPacket(int itemId, int playerId, int amount) {
        this.itemId = itemId;
        this.playerId = playerId;
        this.amount = amount;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.itemId = friendlyByteBuf.readVarInt();
        this.playerId = friendlyByteBuf.readVarInt();
        this.amount = friendlyByteBuf.readVarInt();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeVarInt(this.itemId);
        buffer.writeVarInt(this.playerId);
        buffer.writeVarInt(this.amount);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleTakeItemEntity(this);
    }

    @Environment(EnvType.CLIENT)
    public int getItemId() {
        return this.itemId;
    }

    @Environment(EnvType.CLIENT)
    public int getPlayerId() {
        return this.playerId;
    }

    @Environment(EnvType.CLIENT)
    public int getAmount() {
        return this.amount;
    }
}

