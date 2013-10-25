package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class PlayerInteractBlockC2SPacket extends Packet {
    private int field_8830;
    private int field_8831;
    private int field_8832;
    private int directionId;
    private ItemStack stack;
    private float distanceX;
    private float distanceY;
    private float distanceZ;

    public PlayerInteractBlockC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerInteractBlockC2SPacket(int var1, int var2, int var3, int var4, ItemStack var5, float var6, float var7, float var8) {
        this.field_8830 = var1;
        this.field_8831 = var2;
        this.field_8832 = var3;
        this.directionId = var4;
        this.stack = var5 != null ? var5.copy() : null;
        this.distanceX = var6;
        this.distanceY = var7;
        this.distanceZ = var8;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.field_8830 = var1.readInt();
        this.field_8831 = var1.readUnsignedByte();
        this.field_8832 = var1.readInt();
        this.directionId = var1.readUnsignedByte();
        this.stack = var1.readItemStack();
        this.distanceX = var1.readUnsignedByte() / 16.0F;
        this.distanceY = var1.readUnsignedByte() / 16.0F;
        this.distanceZ = var1.readUnsignedByte() / 16.0F;
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.field_8830);
        var1.writeByte(this.field_8831);
        var1.writeInt(this.field_8832);
        var1.writeByte(this.directionId);
        var1.writeItemStack(this.stack);
        var1.writeByte((int)(this.distanceX * 16.0F));
        var1.writeByte((int)(this.distanceY * 16.0F));
        var1.writeByte((int)(this.distanceZ * 16.0F));
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onPlayerInteractBlock(this);
    }

    public int method_8038() {
        return this.field_8830;
    }

    public int method_8039() {
        return this.field_8831;
    }

    public int method_8040() {
        return this.field_8832;
    }

    public int getDirectionId() {
        return this.directionId;
    }

    public ItemStack getStack() {
        return this.stack;
    }

    public float getDistanceX() {
        return this.distanceX;
    }

    public float getDistanceY() {
        return this.distanceY;
    }

    public float getDistanceZ() {
        return this.distanceZ;
    }
}

