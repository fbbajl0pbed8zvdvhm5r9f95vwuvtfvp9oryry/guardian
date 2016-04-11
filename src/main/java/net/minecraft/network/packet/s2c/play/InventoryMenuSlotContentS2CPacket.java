package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class InventoryMenuSlotContentS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int menuId;
    private int slot;
    private ItemStack item;

    public InventoryMenuSlotContentS2CPacket() {
    }

    public InventoryMenuSlotContentS2CPacket(int i, int j, @Nullable ItemStack itemStack) {
        this.menuId = i;
        this.slot = j;
        this.item = itemStack == null ? null : itemStack.copy();
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleInventoryMenuSlotContent(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.menuId = packetByteBuf.readByte();
        this.slot = packetByteBuf.readShort();
        this.item = packetByteBuf.readItem();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeByte(this.menuId);
        packetByteBuf.writeShort(this.slot);
        packetByteBuf.writeItem(this.item);
    }

    @Environment(EnvType.CLIENT)
    public int getMenuId() {
        return this.menuId;
    }

    @Environment(EnvType.CLIENT)
    public int getSlotId() {
        return this.slot;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public ItemStack getItem() {
        return this.item;
    }
}

