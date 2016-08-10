package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.inventory.menu.ActionType;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class InventoryMenuClickSlotC2SPacket implements Packet<ServerPlayPacketHandler> {
    private int menuId;
    private int slot;
    private int clickData;
    private short interactionId;
    private ItemStack item = ItemStack.EMPTY;
    private ActionType action;

    public InventoryMenuClickSlotC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public InventoryMenuClickSlotC2SPacket(int i, int j, int k, ActionType actionType, ItemStack itemStack, short s) {
        this.menuId = i;
        this.slot = j;
        this.clickData = k;
        this.item = itemStack.isEmpty() ? ItemStack.EMPTY : itemStack.copy();
        this.interactionId = s;
        this.action = actionType;
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleInventoryMenuClickSlot(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.menuId = packetByteBuf.readByte();
        this.slot = packetByteBuf.readShort();
        this.clickData = packetByteBuf.readByte();
        this.interactionId = packetByteBuf.readShort();
        this.action = packetByteBuf.readEnum(ActionType.class);
        this.item = packetByteBuf.readItem();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeByte(this.menuId);
        packetByteBuf.writeShort(this.slot);
        packetByteBuf.writeByte(this.clickData);
        packetByteBuf.writeShort(this.interactionId);
        packetByteBuf.writeEnum(this.action);
        packetByteBuf.writeItem(this.item);
    }

    public int getMenuId() {
        return this.menuId;
    }

    public int getSlot() {
        return this.slot;
    }

    public int getClickData() {
        return this.clickData;
    }

    public short getActionId() {
        return this.interactionId;
    }

    public ItemStack getItem() {
        return this.item;
    }

    public ActionType getAction() {
        return this.action;
    }
}

