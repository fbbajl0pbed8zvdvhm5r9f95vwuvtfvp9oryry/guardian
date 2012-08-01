package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.entity.ItemEntity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.util.math.MathHelper;

public class ItemDropS2CPacket extends Packet {
    public int entityId;
    public int x;
    public int y;
    public int z;
    public byte velocityX;
    public byte velocityY;
    public byte velocityZ;
    public int itemId;
    public int itemCount;
    public int itemMeta;

    public ItemDropS2CPacket() {
    }

    public ItemDropS2CPacket(ItemEntity var1) {
        this.entityId = var1.id;
        this.itemId = var1.stack.id;
        this.itemCount = var1.stack.count;
        this.itemMeta = var1.stack.getData();
        this.x = MathHelper.floor(var1.x * 32.0);
        this.y = MathHelper.floor(var1.y * 32.0);
        this.z = MathHelper.floor(var1.z * 32.0);
        this.velocityX = (byte)(var1.velocityX * 128.0);
        this.velocityY = (byte)(var1.velocityY * 128.0);
        this.velocityZ = (byte)(var1.velocityZ * 128.0);
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.entityId = var1.readInt();
        this.itemId = var1.readShort();
        this.itemCount = var1.readByte();
        this.itemMeta = var1.readShort();
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
        this.velocityX = var1.readByte();
        this.velocityY = var1.readByte();
        this.velocityZ = var1.readByte();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.entityId);
        var1.writeShort(this.itemId);
        var1.writeByte(this.itemCount);
        var1.writeShort(this.itemMeta);
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
        var1.writeByte(this.velocityX);
        var1.writeByte(this.velocityY);
        var1.writeByte(this.velocityZ);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onItemDrop(this);
    }

    @Override
    public int getSize() {
        return 24;
    }
}

