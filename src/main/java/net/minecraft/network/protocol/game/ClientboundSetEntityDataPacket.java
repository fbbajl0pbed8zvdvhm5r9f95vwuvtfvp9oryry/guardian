package net.minecraft.network.protocol.game;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.SynchedEntityData;

public record ClientboundSetEntityDataPacket(int id, List<SynchedEntityData.DataValue<?>> packedItems) implements Packet<ClientGamePacketListener> {
    public static final int EOF_MARKER = 255;

    public ClientboundSetEntityDataPacket(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readVarInt(), unpack(friendlyByteBuf));
    }

    public ClientboundSetEntityDataPacket(int i, List<SynchedEntityData.DataValue<?>> list) {
        this.id = i;
        this.packedItems = list;
    }

    private static void pack(List<SynchedEntityData.DataValue<?>> list, FriendlyByteBuf friendlyByteBuf) {
        Iterator var2 = list.iterator();

        while(var2.hasNext()) {
            SynchedEntityData.DataValue<?> dataValue = (SynchedEntityData.DataValue)var2.next();
            dataValue.write(friendlyByteBuf);
        }

        friendlyByteBuf.writeByte(255);
    }

    private static List<SynchedEntityData.DataValue<?>> unpack(FriendlyByteBuf friendlyByteBuf) {
        List<SynchedEntityData.DataValue<?>> list = new ArrayList();

        short i;
        while((i = friendlyByteBuf.readUnsignedByte()) != 255) {
            list.add(SynchedEntityData.DataValue.read(friendlyByteBuf, i));
        }

        return list;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeVarInt(this.id);
        pack(this.packedItems, friendlyByteBuf);
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handleSetEntityData(this);
    }

    public int id() {
        return this.id;
    }

    public List<SynchedEntityData.DataValue<?>> packedItems() {
        return this.packedItems;
    }
}

