package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ClientboundHorseScreenOpenPacket implements Packet<ClientGamePacketListener> {
    private int containerId;
    private int size;
    private int entityId;

    public ClientboundHorseScreenOpenPacket() {
    }

    public ClientboundHorseScreenOpenPacket(int containerId, int size, int entityId) {
        this.containerId = containerId;
        this.size = size;
        this.entityId = entityId;
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleHorseScreenOpen(this);
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.containerId = friendlyByteBuf.readUnsignedByte();
        this.size = friendlyByteBuf.readVarInt();
        this.entityId = friendlyByteBuf.readInt();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeByte(this.containerId);
        buffer.writeVarInt(this.size);
        buffer.writeInt(this.entityId);
    }

    @Environment(EnvType.CLIENT)
    public int getContainerId() {
        return this.containerId;
    }

    @Environment(EnvType.CLIENT)
    public int getSize() {
        return this.size;
    }

    @Environment(EnvType.CLIENT)
    public int getEntityId() {
        return this.entityId;
    }
}

