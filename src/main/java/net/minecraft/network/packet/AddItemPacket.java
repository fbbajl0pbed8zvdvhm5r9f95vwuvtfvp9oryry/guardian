package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.entity.ItemEntity;
import net.minecraft.network.PacketHandler;
import net.minecraft.util.math.MathHelper;

public class AddItemPacket extends Packet {
    public int id;
    public int x;
    public int y;
    public int z;
    public byte velocityX;
    public byte velocityY;
    public byte velocityZ;
    public int item;
    public int stackSize;
    public int metadata;

    public AddItemPacket() {
    }

    public AddItemPacket(ItemEntity var1) {
        this.id = var1.networkId;
        this.item = var1.item.id;
        this.stackSize = var1.item.size;
        this.metadata = var1.item.getMetadata();
        this.x = MathHelper.floor(var1.x * 32.0);
        this.y = MathHelper.floor(var1.y * 32.0);
        this.z = MathHelper.floor(var1.z * 32.0);
        this.velocityX = (byte)(var1.velocityX * 128.0);
        this.velocityY = (byte)(var1.velocityY * 128.0);
        this.velocityZ = (byte)(var1.velocityZ * 128.0);
    }

    @Override
    public void read(DataInputStream var1) {
        this.id = var1.readInt();
        this.item = var1.readShort();
        this.stackSize = var1.readByte();
        this.metadata = var1.readShort();
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
        this.velocityX = var1.readByte();
        this.velocityY = var1.readByte();
        this.velocityZ = var1.readByte();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeInt(this.id);
        var1.writeShort(this.item);
        var1.writeByte(this.stackSize);
        var1.writeShort(this.metadata);
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
        var1.writeByte(this.velocityX);
        var1.writeByte(this.velocityY);
        var1.writeByte(this.velocityZ);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleAddItem(this);
    }

    @Override
    public int getSize() {
        return 24;
    }
}

