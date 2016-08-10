package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class CreativeMenuSlotC2SPacket implements Packet<ServerPlayPacketHandler> {
    private int slot;
    private ItemStack item = ItemStack.EMPTY;

    public CreativeMenuSlotC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public CreativeMenuSlotC2SPacket(int i, ItemStack itemStack) {
        this.slot = i;
        this.item = itemStack.isEmpty() ? ItemStack.EMPTY : itemStack.copy();
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleCreativeMenuSlot(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.slot = packetByteBuf.readShort();
        this.item = packetByteBuf.readItem();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeShort(this.slot);
        packetByteBuf.writeItem(this.item);
    }

    public int getSlotId() {
        return this.slot;
    }

    public ItemStack getItem() {
        return this.item;
    }
}

