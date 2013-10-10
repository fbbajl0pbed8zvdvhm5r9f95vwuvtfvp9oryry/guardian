package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class InventoryMenuClickSlotC2SPacket extends Packet {
    public int menuId;
    public int slot;
    public int clickData;
    public short interactionId;
    public ItemStack item;
    public int action;

    public InventoryMenuClickSlotC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public InventoryMenuClickSlotC2SPacket(int var1, int var2, int var3, int var4, ItemStack var5, short var6) {
        this.menuId = var1;
        this.slot = var2;
        this.clickData = var3;
        this.item = var5 != null ? var5.copy() : null;
        this.interactionId = var6;
        this.action = var4;
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handleInventoryMenuClickSlot(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.menuId = var1.readByte();
        this.slot = var1.readShort();
        this.clickData = var1.readByte();
        this.interactionId = var1.readShort();
        this.action = var1.readByte();
        this.item = var1.readItem();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.menuId);
        var1.writeShort(this.slot);
        var1.writeByte(this.clickData);
        var1.writeShort(this.interactionId);
        var1.writeByte(this.action);
        var1.writeItem(this.item);
    }

    @Override
    public String asString() {
        return this.item != null
            ? String.format(
                "id=%d, slot=%d, button=%d, type=%d, itemid=%d, itemcount=%d, itemaux=%d",
                this.menuId,
                this.slot,
                this.clickData,
                this.action,
                Item.getId(this.item.getItem()),
                this.item.size,
                this.item.getMetadata()
            )
            : String.format("id=%d, slot=%d, button=%d, type=%d, itemid=-1", this.menuId, this.slot, this.clickData, this.action);
    }
}

