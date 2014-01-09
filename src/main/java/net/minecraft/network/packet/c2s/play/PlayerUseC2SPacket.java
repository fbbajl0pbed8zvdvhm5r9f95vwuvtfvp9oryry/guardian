package net.minecraft.network.packet.c2s.play;

import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import net.minecraft.util.math.BlockPos;

public class PlayerUseC2SPacket extends Packet {
    private static final BlockPos INVALID_POS = new BlockPos(-1, -1, -1);
    private BlockPos pos;
    private int face;
    private ItemStack itemInHand;
    private float faceX;
    private float faceY;
    private float faceZ;

    public PlayerUseC2SPacket() {
    }

    public PlayerUseC2SPacket(ItemStack var1) {
        this(INVALID_POS, 255, var1, 0.0F, 0.0F, 0.0F);
    }

    public PlayerUseC2SPacket(BlockPos var1, int var2, ItemStack var3, float var4, float var5, float var6) {
        this.pos = var1;
        this.face = var2;
        this.itemInHand = var3 != null ? var3.copy() : null;
        this.faceX = var4;
        this.faceY = var5;
        this.faceZ = var6;
    }

    @Override
    public void read(PacketByteBuf var1) {
        int var2 = var1.readInt();
        short var3 = var1.readUnsignedByte();
        int var4 = var1.readInt();
        this.pos = new BlockPos(var2, var3, var4);
        this.face = var1.readUnsignedByte();
        this.itemInHand = var1.readItem();
        this.faceX = var1.readUnsignedByte() / 16.0F;
        this.faceY = var1.readUnsignedByte() / 16.0F;
        this.faceZ = var1.readUnsignedByte() / 16.0F;
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.pos.getX());
        var1.writeByte(this.pos.getY());
        var1.writeInt(this.pos.getZ());
        var1.writeByte(this.face);
        var1.writeItem(this.itemInHand);
        var1.writeByte((int)(this.faceX * 16.0F));
        var1.writeByte((int)(this.faceY * 16.0F));
        var1.writeByte((int)(this.faceZ * 16.0F));
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handlePlayerUse(this);
    }

    public BlockPos getPos() {
        return this.pos;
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

