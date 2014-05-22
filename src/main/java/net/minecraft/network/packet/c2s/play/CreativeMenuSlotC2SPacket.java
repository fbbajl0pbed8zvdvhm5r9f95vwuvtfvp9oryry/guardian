package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class CreativeMenuSlotC2SPacket implements Packet {
    private int slot;
    private ItemStack item;

    public CreativeMenuSlotC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public CreativeMenuSlotC2SPacket(int var1, ItemStack var2) {
        this.slot = var1;
        this.item = var2 != null ? var2.copy() : null;
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handleCreativeMenuSlot(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.slot = var1.readShort();
        this.item = var1.readItem();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeShort(this.slot);
        var1.writeItem(this.item);
    }

    public int getSlotId() {
        return this.slot;
    }

    public ItemStack getItem() {
        return this.item;
    }
}

