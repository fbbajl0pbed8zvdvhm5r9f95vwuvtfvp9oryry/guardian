package net.minecraft.network.packet.c2s.play;

import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.math.BlockPos;

public class PlayerInteractBlockC2SPacket implements Packet {
    private static final BlockPos UNKNOWN_POS = new BlockPos(-1, -1, -1);
    private BlockPos pos;
    private int directionId;
    private ItemStack stack;
    private float distanceX;
    private float distanceY;
    private float distanceZ;

    public PlayerInteractBlockC2SPacket() {
    }

    public PlayerInteractBlockC2SPacket(ItemStack var1) {
        this(UNKNOWN_POS, 255, var1, 0.0F, 0.0F, 0.0F);
    }

    public PlayerInteractBlockC2SPacket(BlockPos var1, int var2, ItemStack var3, float var4, float var5, float var6) {
        this.pos = var1;
        this.directionId = var2;
        this.stack = var3 != null ? var3.copy() : null;
        this.distanceX = var4;
        this.distanceY = var5;
        this.distanceZ = var6;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.pos = var1.readBlockPos();
        this.directionId = var1.readUnsignedByte();
        this.stack = var1.readItemStack();
        this.distanceX = var1.readUnsignedByte() / 16.0F;
        this.distanceY = var1.readUnsignedByte() / 16.0F;
        this.distanceZ = var1.readUnsignedByte() / 16.0F;
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeBlockPos(this.pos);
        var1.writeByte(this.directionId);
        var1.writeItemStack(this.stack);
        var1.writeByte((int)(this.distanceX * 16.0F));
        var1.writeByte((int)(this.distanceY * 16.0F));
        var1.writeByte((int)(this.distanceZ * 16.0F));
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onPlayerInteractBlock(this);
    }

    public BlockPos getPos() {
        return this.pos;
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

