package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketHandler;

public class CreativeMenuSlotPacket extends Packet {
    public int slot;
    public ItemStack item;

    public CreativeMenuSlotPacket() {
    }

    @Environment(EnvType.CLIENT)
    public CreativeMenuSlotPacket(int var1, ItemStack var2) {
        this.slot = var1;
        this.item = var2 != null ? var2.copy() : null;
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleCreativeMenuSlot(this);
    }

    @Override
    public void read(DataInputStream var1) {
        this.slot = var1.readShort();
        this.item = readItem(var1);
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeShort(this.slot);
        writeItem(this.item, var1);
    }

    @Override
    public int getSize() {
        return 8;
    }
}

