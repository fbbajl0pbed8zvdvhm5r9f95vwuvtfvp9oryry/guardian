package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ServerboundSetBeaconPacket implements Packet<ServerGamePacketListener> {
    private final int primary;
    private final int secondary;

    public ServerboundSetBeaconPacket(int primary, int secondary) {
        this.primary = primary;
        this.secondary = secondary;
    }

    public ServerboundSetBeaconPacket(FriendlyByteBuf buffer) {
        this.primary = buffer.readVarInt();
        this.secondary = buffer.readVarInt();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.primary);
        buffer.writeVarInt(this.secondary);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerGamePacketListener handler) {
        handler.handleSetBeaconPacket(this);
    }

    public int getPrimary() {
        return this.primary;
    }

    public int getSecondary() {
        return this.secondary;
    }
}

