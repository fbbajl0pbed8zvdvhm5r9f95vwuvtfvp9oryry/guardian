package net.minecraft.network.packet.c2s.play;

import java.io.DataInput;
import java.io.DataOutput;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class PlayerInteractBlockC2SPacket extends Packet {
    private int x;
    private int y;
    private int z;
    private int side;
    private ItemStack stack;
    private float field_2683;
    private float field_2684;
    private float field_2685;

    public PlayerInteractBlockC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerInteractBlockC2SPacket(int var1, int var2, int var3, int var4, ItemStack var5, float var6, float var7, float var8) {
        this.x = var1;
        this.y = var2;
        this.z = var3;
        this.side = var4;
        this.stack = var5 != null ? var5.copy() : null;
        this.field_2683 = var6;
        this.field_2684 = var7;
        this.field_2685 = var8;
    }

    @Override
    public void read(DataInput var1) {
        this.x = var1.readInt();
        this.y = var1.readUnsignedByte();
        this.z = var1.readInt();
        this.side = var1.readUnsignedByte();
        this.stack = readStack(var1);
        this.field_2683 = var1.readUnsignedByte() / 16.0F;
        this.field_2684 = var1.readUnsignedByte() / 16.0F;
        this.field_2685 = var1.readUnsignedByte() / 16.0F;
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeInt(this.x);
        var1.write(this.y);
        var1.writeInt(this.z);
        var1.write(this.side);
        writeStack(this.stack, var1);
        var1.write((int)(this.field_2683 * 16.0F));
        var1.write((int)(this.field_2684 * 16.0F));
        var1.write((int)(this.field_2685 * 16.0F));
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onPlayerInteractBlock(this);
    }

    @Override
    public int getSize() {
        return 19;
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

    public int getSide() {
        return this.side;
    }

    public ItemStack getStack() {
        return this.stack;
    }

    public float method_1949() {
        return this.field_2683;
    }

    public float method_1950() {
        return this.field_2684;
    }

    public float method_1951() {
        return this.field_2685;
    }
}

