package net.minecraft.network.packet.c2s.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class CreativeInventoryActionC2SPacket extends Packet {
    public int slot;
    public ItemStack stack;

    public CreativeInventoryActionC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public CreativeInventoryActionC2SPacket(int var1, ItemStack var2) {
        this.slot = var1;
        this.stack = var2 != null ? var2.copy() : null;
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onCreativeInventoryAction(this);
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.slot = var1.readShort();
        this.stack = readItemStack(var1);
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeShort(this.slot);
        writeItemStack(this.stack, var1);
    }

    @Override
    public int getSize() {
        return 8;
    }
}

