package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketHandler;

public class InventoryMenuSlotContentPacket extends Packet {
    public int menuId;
    public int slot;
    public ItemStack item;

    public InventoryMenuSlotContentPacket() {
    }

    public InventoryMenuSlotContentPacket(int var1, int var2, ItemStack var3) {
        this.menuId = var1;
        this.slot = var2;
        this.item = var3 == null ? var3 : var3.copy();
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleInventoryMenuSlotContent(this);
    }

    @Override
    public void read(DataInputStream var1) {
        this.menuId = var1.readByte();
        this.slot = var1.readShort();
        this.item = readItem(var1);
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeByte(this.menuId);
        var1.writeShort(this.slot);
        writeItem(this.item, var1);
    }

    @Override
    public int getSize() {
        return 8;
    }
}

