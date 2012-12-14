package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class InventoryS2CPacket extends Packet {
    public int syncId;
    public ItemStack[] contents;

    public InventoryS2CPacket() {
    }

    public InventoryS2CPacket(int var1, List var2) {
        this.syncId = var1;
        this.contents = new ItemStack[var2.size()];

        for (int var3 = 0; var3 < this.contents.length; var3++) {
            ItemStack var4 = (ItemStack)var2.get(var3);
            this.contents[var3] = var4 == null ? null : var4.copy();
        }
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.syncId = var1.readByte();
        short var2 = var1.readShort();
        this.contents = new ItemStack[var2];

        for (int var3 = 0; var3 < var2; var3++) {
            this.contents[var3] = readItemStack(var1);
        }
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeByte(this.syncId);
        var1.writeShort(this.contents.length);

        for (int var2 = 0; var2 < this.contents.length; var2++) {
            writeItemStack(this.contents[var2], var1);
        }
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onInventory(this);
    }

    @Override
    public int getSize() {
        return 3 + this.contents.length * 5;
    }
}

