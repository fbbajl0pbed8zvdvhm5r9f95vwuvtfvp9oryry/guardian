package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class InventoryMenuSlotContentS2CPacket extends Packet {
    private int menuId;
    private int slot;
    private ItemStack item;

    public InventoryMenuSlotContentS2CPacket() {
    }

    public InventoryMenuSlotContentS2CPacket(int var1, int var2, ItemStack var3) {
        this.menuId = var1;
        this.slot = var2;
        this.item = var3 == null ? null : var3.copy();
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleInventoryMenuSlotContent(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.menuId = var1.readUnsignedByte();
        this.slot = var1.readShort();
        this.item = var1.readItem();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.menuId);
        var1.writeShort(this.slot);
        var1.writeItem(this.item);
    }

    @Environment(EnvType.CLIENT)
    public int getMenuId() {
        return this.menuId;
    }

    @Environment(EnvType.CLIENT)
    public int getSlotId() {
        return this.slot;
    }

    @Environment(EnvType.CLIENT)
    public ItemStack getItem() {
        return this.item;
    }
}

