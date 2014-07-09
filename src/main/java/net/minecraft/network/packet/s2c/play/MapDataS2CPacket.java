package net.minecraft.network.packet.s2c.play;

import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.map.MapDecoration;
import net.minecraft.world.map.SavedMapData;

public class MapDataS2CPacket implements Packet {
    private int id;
    private byte scale;
    private MapDecoration[] decorations;
    private int dirtyMinX;
    private int dirtyMinY;
    private int dirtyWidth;
    private int dirtyHeight;
    private byte[] colors;

    public MapDataS2CPacket() {
    }

    public MapDataS2CPacket(int var1, byte var2, Collection var3, byte[] var4, int var5, int var6, int var7, int var8) {
        this.id = var1;
        this.scale = var2;
        this.decorations = var3.toArray(new MapDecoration[var3.size()]);
        this.dirtyMinX = var5;
        this.dirtyMinY = var6;
        this.dirtyWidth = var7;
        this.dirtyHeight = var8;
        this.colors = new byte[var7 * var8];

        for (int var9 = 0; var9 < var7; var9++) {
            for (int var10 = 0; var10 < var8; var10++) {
                this.colors[var9 + var10 * var7] = var4[var5 + var9 + (var6 + var10) * 128];
            }
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
        this.scale = var1.readByte();
        this.decorations = new MapDecoration[var1.readVarInt()];

        for (int var2 = 0; var2 < this.decorations.length; var2++) {
            short var3 = var1.readByte();
            this.decorations[var2] = new MapDecoration((byte)(var3 >> 4 & 15), var1.readByte(), var1.readByte(), (byte)(var3 & 15));
        }

        this.dirtyWidth = var1.readUnsignedByte();
        if (this.dirtyWidth > 0) {
            this.dirtyHeight = var1.readUnsignedByte();
            this.dirtyMinX = var1.readUnsignedByte();
            this.dirtyMinY = var1.readUnsignedByte();
            this.colors = var1.readByteArray();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
        var1.writeByte(this.scale);
        var1.writeVarInt(this.decorations.length);

        for (MapDecoration var5 : this.decorations) {
            var1.writeByte((var5.getType() & 15) << 4 | var5.getRotation() & 15);
            var1.writeByte(var5.getX());
            var1.writeByte(var5.getY());
        }

        var1.writeByte(this.dirtyWidth);
        if (this.dirtyWidth > 0) {
            var1.writeByte(this.dirtyHeight);
            var1.writeByte(this.dirtyMinX);
            var1.writeByte(this.dirtyMinY);
            var1.writeByteArray(this.colors);
        }
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleMapData(this);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public void apply(SavedMapData var1) {
        var1.scale = this.scale;
        var1.decorations.clear();

        for (int var2 = 0; var2 < this.decorations.length; var2++) {
            MapDecoration var3 = this.decorations[var2];
            var1.decorations.put("icon-" + var2, var3);
        }

        for (int var4 = 0; var4 < this.dirtyWidth; var4++) {
            for (int var5 = 0; var5 < this.dirtyHeight; var5++) {
                var1.colors[this.dirtyMinX + var4 + (this.dirtyMinY + var5) * 128] = this.colors[var4 + var5 * this.dirtyWidth];
            }
        }
    }
}

