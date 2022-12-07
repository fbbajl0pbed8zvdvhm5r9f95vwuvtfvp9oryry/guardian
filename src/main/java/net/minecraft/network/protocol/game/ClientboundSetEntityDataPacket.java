package net.minecraft.network.protocol.game;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.SynchedEntityData;

public record ClientboundSetEntityDataPacket(int id, List<SynchedEntityData.DataValue<?>> packedItems) implements Packet<ClientGamePacketListener> {
    public static final int EOF_MARKER = 255;

    public ClientboundSetEntityDataPacket(FriendlyByteBuf buffer) {
        this(buffer.readVarInt(), unpack(buffer));
    }

    private static void pack(List<SynchedEntityData.DataValue<?>> values, FriendlyByteBuf buffer) {
        for (SynchedEntityData.DataValue<?> dataValue : values) {
            dataValue.write(buffer);
        }

        buffer.writeByte(255);
    }

    private static List<SynchedEntityData.DataValue<?>> unpack(FriendlyByteBuf buffer) {
        List<SynchedEntityData.DataValue<?>> list = new ArrayList<>();

        int i;
        while ((i = buffer.readUnsignedByte()) != 255) {
            list.add(SynchedEntityData.DataValue.read(buffer, i));
        }

        return list;
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.id);
        pack(this.packedItems, buffer);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleSetEntityData(this);
    }
}

