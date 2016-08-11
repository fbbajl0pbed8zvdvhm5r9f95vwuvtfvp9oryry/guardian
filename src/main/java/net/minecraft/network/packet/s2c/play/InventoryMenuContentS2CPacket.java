package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.DefaultedList;

public class InventoryMenuContentS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int menuId;
    private List<ItemStack> items;

    public InventoryMenuContentS2CPacket() {
    }

    public InventoryMenuContentS2CPacket(int i, DefaultedList<ItemStack> defaultedList) {
        this.menuId = i;
        this.items = DefaultedList.of(defaultedList.size(), ItemStack.EMPTY);

        for (int j = 0; j < this.items.size(); j++) {
            ItemStack itemStack = defaultedList.get(j);
            if (!itemStack.isEmpty()) {
                this.items.set(j, itemStack.copy());
            }
        }
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.menuId = packetByteBuf.readUnsignedByte();
        int i = packetByteBuf.readShort();
        this.items = DefaultedList.of(i, ItemStack.EMPTY);

        for (int j = 0; j < i; j++) {
            this.items.set(j, packetByteBuf.readItem());
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeByte(this.menuId);
        packetByteBuf.writeShort(this.items.size());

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
    public List<ItemStack> getItems() {
        return this.items;
    }
}

