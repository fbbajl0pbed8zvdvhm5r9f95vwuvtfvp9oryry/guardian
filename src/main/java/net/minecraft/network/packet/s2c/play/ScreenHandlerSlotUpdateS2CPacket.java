package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class ScreenHandlerSlotUpdateS2CPacket extends Packet {
    private int syncId;
    private int slot;
    private ItemStack stack;

    public ScreenHandlerSlotUpdateS2CPacket() {
    }

    public ScreenHandlerSlotUpdateS2CPacket(int var1, int var2, ItemStack var3) {
        this.syncId = var1;
        this.slot = var2;
        this.stack = var3 == null ? null : var3.copy();
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onScreenHandlerSlotUpdate(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.syncId = var1.readUnsignedByte();
        this.slot = var1.readShort();
        this.stack = var1.readItemStack();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.syncId);
        var1.writeShort(this.slot);
        var1.writeItemStack(this.stack);
    }

    @Environment(EnvType.CLIENT)
    public int getSyncId() {
        return this.syncId;
    }

    @Environment(EnvType.CLIENT)
    public int getSlot() {
        return this.slot;
    }

    @Environment(EnvType.CLIENT)
    public ItemStack getItemStack() {
        return this.stack;
    }
}

