package net.minecraft.network.protocol.game;

import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.SynchedEntityData;

public class ClientboundSetEntityDataPacket implements Packet<ClientGamePacketListener> {
    private int id;
    private List<SynchedEntityData.DataItem<?>> packedItems;

    public ClientboundSetEntityDataPacket() {
    }

    public ClientboundSetEntityDataPacket(int id, SynchedEntityData entityData, boolean sendAll) {
        this.id = id;
        if (sendAll) {
            this.packedItems = entityData.getAll();
            entityData.clearDirty();
        } else {
            this.packedItems = entityData.packDirty();
        }
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.id = friendlyByteBuf.readVarInt();
        this.packedItems = SynchedEntityData.unpack(friendlyByteBuf);
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeVarInt(this.id);
        SynchedEntityData.pack(this.packedItems, buffer);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleSetEntityData(this);
    }

    @Environment(EnvType.CLIENT)
    public List<SynchedEntityData.DataItem<?>> getUnpackedData() {
        return this.packedItems;
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }
}

