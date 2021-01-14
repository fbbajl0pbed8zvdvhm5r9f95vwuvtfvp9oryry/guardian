package net.minecraft.network.protocol.game;

import java.io.IOException;
import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public class ClientboundMapItemDataPacket implements Packet<ClientGamePacketListener> {
    private int mapId;
    private byte scale;
    private boolean trackingPosition;
    private boolean locked;
    private MapDecoration[] decorations;
    private int startX;
    private int startY;
    private int width;
    private int height;
    private byte[] mapColors;

    public ClientboundMapItemDataPacket() {
    }

    public ClientboundMapItemDataPacket(int i, byte b, boolean bl, boolean bl2, Collection<MapDecoration> collection, byte[] bs, int j, int k, int l, int m) {
        this.mapId = i;
        this.scale = b;
        this.trackingPosition = bl;
        this.locked = bl2;
        this.decorations = collection.toArray(new MapDecoration[collection.size()]);
        this.startX = j;
        this.startY = k;
        this.width = l;
        this.height = m;
        this.mapColors = new byte[l * m];

        for (int n = 0; n < l; n++) {
            for (int o = 0; o < m; o++) {
                this.mapColors[n + o * l] = bs[j + n + (k + o) * 128];
            }
        }
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.mapId = friendlyByteBuf.readVarInt();
        this.scale = friendlyByteBuf.readByte();
        this.trackingPosition = friendlyByteBuf.readBoolean();
        this.locked = friendlyByteBuf.readBoolean();
        this.decorations = new MapDecoration[friendlyByteBuf.readVarInt()];

        for (int i = 0; i < this.decorations.length; i++) {
            MapDecoration.Type type = friendlyByteBuf.readEnum(MapDecoration.Type.class);
            this.decorations[i] = new MapDecoration(
                type,
                friendlyByteBuf.readByte(),
                friendlyByteBuf.readByte(),
                (byte)(friendlyByteBuf.readByte() & 15),
                friendlyByteBuf.readBoolean() ? friendlyByteBuf.readComponent() : null
            );
        }

        this.width = friendlyByteBuf.readUnsignedByte();
        if (this.width > 0) {
            this.height = friendlyByteBuf.readUnsignedByte();
            this.startX = friendlyByteBuf.readUnsignedByte();
            this.startY = friendlyByteBuf.readUnsignedByte();
            this.mapColors = friendlyByteBuf.readByteArray();
        }
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeVarInt(this.mapId);
        buffer.writeByte(this.scale);
        buffer.writeBoolean(this.trackingPosition);
        buffer.writeBoolean(this.locked);
        buffer.writeVarInt(this.decorations.length);

        for (MapDecoration mapDecoration : this.decorations) {
            buffer.writeEnum(mapDecoration.getType());
            buffer.writeByte(mapDecoration.getX());
            buffer.writeByte(mapDecoration.getY());
            buffer.writeByte(mapDecoration.getRot() & 15);
            if (mapDecoration.getName() != null) {
                buffer.writeBoolean(true);
                buffer.writeComponent(mapDecoration.getName());
            } else {
                buffer.writeBoolean(false);
            }
        }

        buffer.writeByte(this.width);
        if (this.width > 0) {
            buffer.writeByte(this.height);
            buffer.writeByte(this.startX);
            buffer.writeByte(this.startY);
            buffer.writeByteArray(this.mapColors);
        }
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleMapItemData(this);
    }

    @Environment(EnvType.CLIENT)
    public int getMapId() {
        return this.mapId;
    }

    /**
     * Sets new MapData from the packet to given MapData param
     */
    @Environment(EnvType.CLIENT)
    public void applyToMap(MapItemSavedData mapdata) {
        mapdata.scale = this.scale;
        mapdata.trackingPosition = this.trackingPosition;
        mapdata.locked = this.locked;
        mapdata.decorations.clear();

        for (int i = 0; i < this.decorations.length; i++) {
            MapDecoration mapDecoration = this.decorations[i];
            mapdata.decorations.put("icon-" + i, mapDecoration);
        }

        for (int j = 0; j < this.width; j++) {
            for (int k = 0; k < this.height; k++) {
                mapdata.colors[this.startX + j + (this.startY + k) * 128] = this.mapColors[j + k * this.width];
            }
        }
    }
}

