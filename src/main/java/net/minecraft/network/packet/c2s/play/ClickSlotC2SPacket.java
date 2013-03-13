package net.minecraft.network.packet.c2s.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class ClickSlotC2SPacket extends Packet {
    public int syncId;
    public int slot;
    public int clickData;
    public short field_2436;
    public ItemStack stack;
    public int actionType;

    public ClickSlotC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ClickSlotC2SPacket(int var1, int var2, int var3, int var4, ItemStack var5, short var6) {
        this.syncId = var1;
        this.slot = var2;
        this.clickData = var3;
        this.stack = var5 != null ? var5.copy() : null;
        this.field_2436 = var6;
        this.actionType = var4;
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onClickSlot(this);
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.syncId = var1.readByte();
        this.slot = var1.readShort();
        this.clickData = var1.readByte();
        this.field_2436 = var1.readShort();
        this.actionType = var1.readByte();
        this.stack = readItemStack(var1);
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeByte(this.syncId);
        var1.writeShort(this.slot);
        var1.writeByte(this.clickData);
        var1.writeShort(this.field_2436);
        var1.writeByte(this.actionType);
        writeItemStack(this.stack, var1);
    }

    @Override
    public int getSize() {
        return 11;
    }
}

