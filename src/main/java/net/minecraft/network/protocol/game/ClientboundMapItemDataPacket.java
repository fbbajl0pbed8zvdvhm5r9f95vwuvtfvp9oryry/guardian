package net.minecraft.network.protocol.game;

import com.google.common.collect.Lists;
import java.util.Collection;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public class ClientboundMapItemDataPacket implements Packet<ClientGamePacketListener> {
    private final int mapId;
    private final byte scale;
    private final boolean locked;
    @Nullable
    private final List<MapDecoration> decorations;
    @Nullable
    private final MapItemSavedData.MapPatch colorPatch;

    public ClientboundMapItemDataPacket(
        int mapId, byte scale, boolean locked, @Nullable Collection<MapDecoration> decorations, @Nullable MapItemSavedData.MapPatch colorPatch
    ) {
        this.mapId = mapId;
        this.scale = scale;
        this.locked = locked;
        this.decorations = decorations != null ? Lists.newArrayList(decorations) : null;
        this.colorPatch = colorPatch;
    }

    public ClientboundMapItemDataPacket(FriendlyByteBuf buffer) {
        this.mapId = buffer.readVarInt();
        this.scale = buffer.readByte();
        this.locked = buffer.readBoolean();
        if (buffer.readBoolean()) {
            this.decorations = buffer.readList(
                friendlyByteBuf -> {
                    MapDecoration.Type type = friendlyByteBuf.readEnum(MapDecoration.Type.class);
                    return new MapDecoration(
                        type,
                        friendlyByteBuf.readByte(),
                        friendlyByteBuf.readByte(),
                        (byte)(friendlyByteBuf.readByte() & 15),
                        friendlyByteBuf.readBoolean() ? friendlyByteBuf.readComponent() : null
                    );
                }
            );
        } else {
            this.decorations = null;
        }

        int i = buffer.readUnsignedByte();
        if (i > 0) {
            int j = buffer.readUnsignedByte();
            int k = buffer.readUnsignedByte();
            int l = buffer.readUnsignedByte();
            byte[] bs = buffer.readByteArray();
            this.colorPatch = new MapItemSavedData.MapPatch(k, l, i, j, bs);
        } else {
            this.colorPatch = null;
        }
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.mapId);
        buffer.writeByte(this.scale);
        buffer.writeBoolean(this.locked);
        if (this.decorations != null) {
            buffer.writeBoolean(true);
            buffer.writeCollection(this.decorations, (friendlyByteBuf, mapDecoration) -> {
                friendlyByteBuf.writeEnum(mapDecoration.getType());
                friendlyByteBuf.writeByte(mapDecoration.getX());
                friendlyByteBuf.writeByte(mapDecoration.getY());
                friendlyByteBuf.writeByte(mapDecoration.getRot() & 15);
                if (mapDecoration.getName() != null) {
                    friendlyByteBuf.writeBoolean(true);
                    friendlyByteBuf.writeComponent(mapDecoration.getName());
                } else {
                    friendlyByteBuf.writeBoolean(false);
                }
            });
        } else {
            buffer.writeBoolean(false);
        }

        if (this.colorPatch != null) {
            buffer.writeByte(this.colorPatch.width);
            buffer.writeByte(this.colorPatch.height);
            buffer.writeByte(this.colorPatch.startX);
            buffer.writeByte(this.colorPatch.startY);
            buffer.writeByteArray(this.colorPatch.mapColors);
        } else {
            buffer.writeByte(0);
        }
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleMapItemData(this);
    }

    public int getMapId() {
        return this.mapId;
    }

    /**
     * Sets new MapData from the packet to given MapData param
     */
    public void applyToMap(MapItemSavedData mapdata) {
        if (this.decorations != null) {
            mapdata.addClientSideDecorations(this.decorations);
        }

        if (this.colorPatch != null) {
            this.colorPatch.applyToMap(mapdata);
        }
    }

    public byte getScale() {
        return this.scale;
    }

    public boolean isLocked() {
        return this.locked;
    }
}

