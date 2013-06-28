package net.minecraft.network.packet.s2c.play;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class OpenScreenS2CPacket extends Packet {
    public int syncId;
    public int type;
    public String customName;
    public int size;
    public boolean hasCustomName;
    /**
     * The entity this screen belongs to, used for horse inventories.
     */
    public int entityId;

    public OpenScreenS2CPacket() {
    }

    public OpenScreenS2CPacket(int var1, int var2, String var3, int var4, boolean var5) {
        this.syncId = var1;
        this.type = var2;
        this.customName = var3;
        this.size = var4;
        this.hasCustomName = var5;
    }

    public OpenScreenS2CPacket(int var1, int var2, String var3, int var4, boolean var5, int var6) {
        this(var1, var2, var3, var4, var5);
        this.entityId = var6;
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onOpenScreen(this);
    }

    @Override
    public void read(DataInput var1) {
        this.syncId = var1.readByte() & 255;
        this.type = var1.readByte() & 255;
        this.customName = readString(var1, 32);
        this.size = var1.readByte() & 255;
        this.hasCustomName = var1.readBoolean();
        if (this.type == 11) {
            this.entityId = var1.readInt();
        }
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeByte(this.syncId & 0xFF);
        var1.writeByte(this.type & 0xFF);
        writeString(this.customName, var1);
        var1.writeByte(this.size & 0xFF);
        var1.writeBoolean(this.hasCustomName);
        if (this.type == 11) {
            var1.writeInt(this.entityId);
        }
    }

    @Override
    public int getSize() {
        return this.type == 11 ? 8 + this.customName.length() : 4 + this.customName.length();
    }
}

