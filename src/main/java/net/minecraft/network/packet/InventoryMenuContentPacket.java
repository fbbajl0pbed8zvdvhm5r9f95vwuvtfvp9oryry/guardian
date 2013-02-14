package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketHandler;

public class InventoryMenuContentPacket extends Packet {
    public int menuId;
    public ItemStack[] items;

    public InventoryMenuContentPacket() {
    }

    public InventoryMenuContentPacket(int var1, List<ItemStack> var2) {
        this.menuId = var1;
        this.items = new ItemStack[var2.size()];

        for (int var3 = 0; var3 < this.items.length; var3++) {
            ItemStack var4 = (ItemStack)var2.get(var3);
            this.items[var3] = var4 == null ? null : var4.copy();
        }
    }

    @Override
    public void read(DataInputStream var1) {
        this.menuId = var1.readByte();
        short var2 = var1.readShort();
        this.items = new ItemStack[var2];

        for (int var3 = 0; var3 < var2; var3++) {
            this.items[var3] = readItem(var1);
        }
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeByte(this.menuId);
        var1.writeShort(this.items.length);

        for (int var2 = 0; var2 < this.items.length; var2++) {
            writeItem(this.items[var2], var1);
        }
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleInventoryMenuContent(this);
    }

    @Override
    public int getSize() {
        return 3 + this.items.length * 5;
    }
}

