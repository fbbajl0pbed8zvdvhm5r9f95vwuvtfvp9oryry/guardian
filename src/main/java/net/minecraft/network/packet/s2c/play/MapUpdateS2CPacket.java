package net.minecraft.network.packet.s2c.play;

import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.map.MapIcon;
import net.minecraft.item.map.MapState;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class MapUpdateS2CPacket implements Packet {
    private int id;
    private byte scale;
    private MapIcon[] icons;
    private int startX;
    private int startZ;
    private int width;
    private int height;
    private byte[] colors;

    public MapUpdateS2CPacket() {
    }

    public MapUpdateS2CPacket(int var1, byte var2, Collection var3, byte[] var4, int var5, int var6, int var7, int var8) {
        this.id = var1;
        this.scale = var2;
        this.icons = var3.toArray(new MapIcon[var3.size()]);
        this.startX = var5;
        this.startZ = var6;
        this.width = var7;
        this.height = var8;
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
        this.icons = new MapIcon[var1.readVarInt()];

        for (int var2 = 0; var2 < this.icons.length; var2++) {
            short var3 = var1.readByte();
            this.icons[var2] = new MapIcon((byte)(var3 >> 4 & 15), var1.readByte(), var1.readByte(), (byte)(var3 & 15));
        }

        this.width = var1.readUnsignedByte();
        if (this.width > 0) {
            this.height = var1.readUnsignedByte();
            this.startX = var1.readUnsignedByte();
            this.startZ = var1.readUnsignedByte();
            this.colors = var1.readByteArray();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
        var1.writeByte(this.scale);
        var1.writeVarInt(this.icons.length);

        for (MapIcon var5 : this.icons) {
            var1.writeByte((var5.getTypeId() & 15) << 4 | var5.getRotation() & 15);
            var1.writeByte(var5.getX());
            var1.writeByte(var5.getY());
        }

        var1.writeByte(this.width);
        if (this.width > 0) {
            var1.writeByte(this.height);
            var1.writeByte(this.startX);
            var1.writeByte(this.startZ);
            var1.writeByteArray(this.colors);
        }
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onMapUpdate(this);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public void apply(MapState var1) {
        var1.scale = this.scale;
        var1.icons.clear();

        for (int var2 = 0; var2 < this.icons.length; var2++) {
            MapIcon var3 = this.icons[var2];
            var1.icons.put("icon-" + var2, var3);
        }

        for (int var4 = 0; var4 < this.width; var4++) {
            for (int var5 = 0; var5 < this.height; var5++) {
                var1.colors[this.startX + var4 + (this.startZ + var5) * 128] = this.colors[var4 + var5 * this.width];
            }
        }
    }
}

