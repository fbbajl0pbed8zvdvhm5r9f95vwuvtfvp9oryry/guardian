package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketHandler;

public class InventoryMenuClickSlotPacket extends Packet {
    public int menuId;
    public int slot;
    public int clickData;
    public short interactionId;
    public ItemStack item;
    public int action;

    public InventoryMenuClickSlotPacket() {
    }

    @Environment(EnvType.CLIENT)
    public InventoryMenuClickSlotPacket(int var1, int var2, int var3, int var4, ItemStack var5, short var6) {
        this.menuId = var1;
        this.slot = var2;
        this.clickData = var3;
        this.item = var5 != null ? var5.copy() : null;
        this.interactionId = var6;
        this.action = var4;
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleInventoryMenuClickSlot(this);
    }

    @Override
    public void read(DataInputStream var1) {
        this.menuId = var1.readByte();
        this.slot = var1.readShort();
        this.clickData = var1.readByte();
        this.interactionId = var1.readShort();
        this.action = var1.readByte();
        this.item = readItem(var1);
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeByte(this.menuId);
        var1.writeShort(this.slot);
        var1.writeByte(this.clickData);
        var1.writeShort(this.interactionId);
        var1.writeByte(this.action);
        writeItem(this.item, var1);
    }

    @Override
    public int getSize() {
        return 11;
    }
}

