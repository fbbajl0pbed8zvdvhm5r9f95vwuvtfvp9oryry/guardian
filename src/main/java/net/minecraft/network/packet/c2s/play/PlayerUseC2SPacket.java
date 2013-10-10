package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class PlayerUseC2SPacket extends Packet {
    private int x;
    private int y;
    private int z;
    private int face;
    private ItemStack itemInHand;
    private float faceX;
    private float faceY;
    private float faceZ;

    public PlayerUseC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerUseC2SPacket(int var1, int var2, int var3, int var4, ItemStack var5, float var6, float var7, float var8) {
        this.x = var1;
        this.y = var2;
        this.z = var3;
        this.face = var4;
        this.itemInHand = var5 != null ? var5.copy() : null;
        this.faceX = var6;
        this.faceY = var7;
        this.faceZ = var8;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.x = var1.readInt();
        this.y = var1.readUnsignedByte();
        this.z = var1.readInt();
        this.face = var1.readUnsignedByte();
        this.itemInHand = var1.readItem();
        this.faceX = var1.readUnsignedByte() / 16.0F;
        this.faceY = var1.readUnsignedByte() / 16.0F;
        this.faceZ = var1.readUnsignedByte() / 16.0F;
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.x);
        var1.writeByte(this.y);
        var1.writeInt(this.z);
        var1.writeByte(this.face);
        var1.writeItem(this.itemInHand);
        var1.writeByte((int)(this.faceX * 16.0F));
        var1.writeByte((int)(this.faceY * 16.0F));
        var1.writeByte((int)(this.faceZ * 16.0F));
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handlePlayerUse(this);
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public int getZ() {
        return this.z;
    }

    public int getFace() {
        return this.face;
    }

    public ItemStack getItemInHand() {
        return this.itemInHand;
    }

    public float getFaceX() {
        return this.faceX;
    }

    public float getFaceY() {
        return this.faceY;
    }

    public float getFaceZ() {
        return this.faceZ;
    }
}

