package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class CreativeInventoryActionC2SPacket implements Packet {
    private int slot;
    private ItemStack stack;

    public CreativeInventoryActionC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public CreativeInventoryActionC2SPacket(int var1, ItemStack var2) {
        this.slot = var1;
        this.stack = var2 != null ? var2.copy() : null;
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onCreativeInventoryAction(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.slot = var1.readShort();
        this.stack = var1.readItemStack();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeShort(this.slot);
        var1.writeItemStack(this.stack);
    }

    public int getSlot() {
        return this.slot;
    }

    public ItemStack getItemStack() {
        return this.stack;
    }
}

