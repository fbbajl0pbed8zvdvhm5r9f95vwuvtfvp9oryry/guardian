package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public record ClientboundRespawnPacket(CommonPlayerSpawnInfo commonPlayerSpawnInfo, byte dataToKeep) implements Packet<ClientGamePacketListener> {
    public static final byte KEEP_ATTRIBUTES = 1;
    public static final byte KEEP_ENTITY_DATA = 2;
    public static final byte KEEP_ALL_DATA = 3;

    public ClientboundRespawnPacket(FriendlyByteBuf buffer) {
        this(new CommonPlayerSpawnInfo(buffer), buffer.readByte());
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        this.commonPlayerSpawnInfo.write(buffer);
        buffer.writeByte(this.dataToKeep);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleRespawn(this);
    }

    public boolean shouldKeep(byte data) {
        return (this.dataToKeep & data) != 0;
    }
}

