package net.minecraft.network.protocol.game;

import java.io.IOException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.Entity;

public class ClientboundSetEntityLinkPacket implements Packet<ClientGamePacketListener> {
    private int sourceId;
    /**
     * The entity that is holding the leash, or -1 to clear the holder.
     */
    private int destId;

    public ClientboundSetEntityLinkPacket() {
    }

    /**
     * @param destination The entity to link to or {@code null} to break any existing link.
     */
    public ClientboundSetEntityLinkPacket(Entity source, @Nullable Entity destination) {
        this.sourceId = source.getId();
        this.destId = destination != null ? destination.getId() : 0;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.sourceId = friendlyByteBuf.readInt();
        this.destId = friendlyByteBuf.readInt();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeInt(this.sourceId);
        buffer.writeInt(this.destId);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleEntityLinkPacket(this);
    }

    @Environment(EnvType.CLIENT)
    public int getSourceId() {
        return this.sourceId;
    }

    @Environment(EnvType.CLIENT)
    public int getDestId() {
        return this.destId;
    }
}

