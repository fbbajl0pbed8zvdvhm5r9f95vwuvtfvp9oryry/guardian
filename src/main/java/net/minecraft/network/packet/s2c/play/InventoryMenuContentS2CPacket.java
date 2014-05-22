package net.minecraft.network.packet.s2c.play;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class InventoryMenuContentS2CPacket implements Packet {
    private int menuId;
    private ItemStack[] items;

    public InventoryMenuContentS2CPacket() {
    }

    public InventoryMenuContentS2CPacket(int var1, List var2) {
        this.menuId = var1;
        this.items = new ItemStack[var2.size()];

        for (int var3 = 0; var3 < this.items.length; var3++) {
            ItemStack var4 = (ItemStack)var2.get(var3);
            this.items[var3] = var4 == null ? null : var4.copy();
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.menuId = var1.readUnsignedByte();
        short var2 = var1.readShort();
        this.items = new ItemStack[var2];

        for (int var3 = 0; var3 < var2; var3++) {
            this.items[var3] = var1.readItem();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.menuId);
        var1.writeShort(this.items.length);

        for (ItemStack var5 : this.items) {
            var1.writeItem(var5);
        }
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleInventoryMenuContent(this);
    }

    @Environment(EnvType.CLIENT)
    public int getMenuId() {
        return this.menuId;
    }

    @Environment(EnvType.CLIENT)
    public ItemStack[] getItems() {
        return this.items;
    }
}

