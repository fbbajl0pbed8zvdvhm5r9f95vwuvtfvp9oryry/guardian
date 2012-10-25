package net.minecraft;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.util.math.MathHelper;

public class class_5114 extends Packet {
    public int field_23077;
    public int field_23078;
    public int field_23079;
    public int field_23080;
    public byte field_23081;
    public byte field_23082;
    public byte field_23083;
    public ItemStack field_23084;

    public class_5114() {
    }

    public class_5114(ItemEntity var1) {
        this.field_23077 = var1.id;
        this.field_23084 = var1.field_23087.copy();
        this.field_23078 = MathHelper.floor(var1.x * 32.0);
        this.field_23079 = MathHelper.floor(var1.y * 32.0);
        this.field_23080 = MathHelper.floor(var1.z * 32.0);
        this.field_23081 = (byte)(var1.velocityX * 128.0);
        this.field_23082 = (byte)(var1.velocityY * 128.0);
        this.field_23083 = (byte)(var1.velocityZ * 128.0);
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.field_23077 = var1.readInt();
        this.field_23084 = readItemStack(var1);
        this.field_23078 = var1.readInt();
        this.field_23079 = var1.readInt();
        this.field_23080 = var1.readInt();
        this.field_23081 = var1.readByte();
        this.field_23082 = var1.readByte();
        this.field_23083 = var1.readByte();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.field_23077);
        writeItemStack(this.field_23084, var1);
        var1.writeInt(this.field_23078);
        var1.writeInt(this.field_23079);
        var1.writeInt(this.field_23080);
        var1.writeByte(this.field_23081);
        var1.writeByte(this.field_23082);
        var1.writeByte(this.field_23083);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.method_22510(this);
    }

    @Override
    public int getSize() {
        return 24;
    }
}

