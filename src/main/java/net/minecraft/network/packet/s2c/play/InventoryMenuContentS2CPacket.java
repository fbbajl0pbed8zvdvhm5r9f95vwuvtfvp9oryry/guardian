package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class InventoryMenuContentS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int menuId;
    private ItemStack[] items;

    public InventoryMenuContentS2CPacket() {
    }

    public InventoryMenuContentS2CPacket(int i, List<ItemStack> list) {
        this.menuId = i;
        this.items = new ItemStack[list.size()];

        for (int j = 0; j < this.items.length; j++) {
            ItemStack itemStack = list.get(j);
            this.items[j] = itemStack == null ? null : itemStack.copy();
        }
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.menuId = packetByteBuf.readUnsignedByte();
        int i = packetByteBuf.readShort();
        this.items = new ItemStack[i];

        for (int j = 0; j < i; j++) {
            this.items[j] = packetByteBuf.readItem();
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeByte(this.menuId);
        packetByteBuf.writeShort(this.items.length);

        for (ItemStack itemStack : this.items) {
            packetByteBuf.writeItem(itemStack);
        }
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleInventoryMenuContent(this);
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

