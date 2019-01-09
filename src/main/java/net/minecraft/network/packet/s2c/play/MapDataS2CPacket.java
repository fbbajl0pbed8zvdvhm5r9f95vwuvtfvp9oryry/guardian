package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.map.MapDecoration;
import net.minecraft.world.map.SavedMapData;

public class MapDataS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int id;
    private byte scale;
    private boolean trackingPosition;
    private boolean f_77956460;
    private MapDecoration[] decorations;
    private int dirtyMinX;
    private int dirtyMinY;
    private int dirtyWidth;
    private int dirtyHeight;
    private byte[] colors;

    public MapDataS2CPacket() {
    }

    public MapDataS2CPacket(int i, byte b, boolean bl, boolean bl2, Collection<MapDecoration> collection, byte[] bs, int j, int k, int l, int m) {
        this.id = i;
        this.scale = b;
        this.trackingPosition = bl;
        this.f_77956460 = bl2;
        this.decorations = collection.toArray(new MapDecoration[collection.size()]);
        this.dirtyMinX = j;
        this.dirtyMinY = k;
        this.dirtyWidth = l;
        this.dirtyHeight = m;
        this.colors = new byte[l * m];

        for (int n = 0; n < l; n++) {
            for (int o = 0; o < m; o++) {
                this.colors[n + o * l] = bs[j + n + (k + o) * 128];
            }
        }
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
        this.scale = packetByteBuf.readByte();
        this.trackingPosition = packetByteBuf.readBoolean();
        this.f_77956460 = packetByteBuf.readBoolean();
        this.decorations = new MapDecoration[packetByteBuf.readVarInt()];

        for (int i = 0; i < this.decorations.length; i++) {
            MapDecoration.Type type = packetByteBuf.readEnum(MapDecoration.Type.class);
            this.decorations[i] = new MapDecoration(
                type,
                packetByteBuf.readByte(),
                packetByteBuf.readByte(),
                (byte)(packetByteBuf.readByte() & 15),
                packetByteBuf.readBoolean() ? packetByteBuf.readText() : null
            );
        }

        this.dirtyWidth = packetByteBuf.readUnsignedByte();
        if (this.dirtyWidth > 0) {
            this.dirtyHeight = packetByteBuf.readUnsignedByte();
            this.dirtyMinX = packetByteBuf.readUnsignedByte();
            this.dirtyMinY = packetByteBuf.readUnsignedByte();
            this.colors = packetByteBuf.readByteArray();
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
        packetByteBuf.writeByte(this.scale);
        packetByteBuf.writeBoolean(this.trackingPosition);
        packetByteBuf.writeBoolean(this.f_77956460);
        packetByteBuf.writeVarInt(this.decorations.length);

        for (MapDecoration mapDecoration : this.decorations) {
            packetByteBuf.writeEnum(mapDecoration.getDecorationType());
            packetByteBuf.writeByte(mapDecoration.getX());
            packetByteBuf.writeByte(mapDecoration.getY());
            packetByteBuf.writeByte(mapDecoration.getRotation() & 15);
            if (mapDecoration.getName() != null) {
                packetByteBuf.writeBoolean(true);
                packetByteBuf.writeText(mapDecoration.getName());
            } else {
                packetByteBuf.writeBoolean(false);
            }
        }

        packetByteBuf.writeByte(this.dirtyWidth);
        if (this.dirtyWidth > 0) {
            packetByteBuf.writeByte(this.dirtyHeight);
            packetByteBuf.writeByte(this.dirtyMinX);
            packetByteBuf.writeByte(this.dirtyMinY);
            packetByteBuf.writeByteArray(this.colors);
        }
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleMapData(this);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public void apply(SavedMapData savedMapData) {
        savedMapData.scale = this.scale;
        savedMapData.trackingPosition = this.trackingPosition;
        savedMapData.f_40964241 = this.f_77956460;
        savedMapData.decorations.clear();

        for (int i = 0; i < this.decorations.length; i++) {
            MapDecoration mapDecoration = this.decorations[i];
            savedMapData.decorations.put("icon-" + i, mapDecoration);
        }

        for (int j = 0; j < this.dirtyWidth; j++) {
            for (int k = 0; k < this.dirtyHeight; k++) {
                savedMapData.colors[this.dirtyMinX + j + (this.dirtyMinY + k) * 128] = this.colors[j + k * this.dirtyWidth];
            }
        }
    }
}

