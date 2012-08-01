package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class ScreenHandlerSlotUpdateS2CPacket extends Packet {
    public int syncId;
    public int slot;
    public ItemStack stack;

    public ScreenHandlerSlotUpdateS2CPacket() {
    }

    public ScreenHandlerSlotUpdateS2CPacket(int var1, int var2, ItemStack var3) {
        this.syncId = var1;
        this.slot = var2;
        this.stack = var3 == null ? var3 : var3.copy();
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onScreenHandlerSlotUpdate(this);
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.syncId = var1.readByte();
        this.slot = var1.readShort();
        this.stack = readItemStack(var1);
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeByte(this.syncId);
        var1.writeShort(this.slot);
        writeItemStack(this.stack, var1);
    }

    @Override
    public int getSize() {
        return 8;
    }
}

