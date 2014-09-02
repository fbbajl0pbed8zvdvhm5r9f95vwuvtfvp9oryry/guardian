package net.minecraft.network.packet.s2c.play;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class InventoryS2CPacket implements Packet {
    private int screenId;
    private ItemStack[] stacks;

    public InventoryS2CPacket() {
    }

    public InventoryS2CPacket(int var1, List var2) {
        this.screenId = var1;
        this.stacks = new ItemStack[var2.size()];

        for (int var3 = 0; var3 < this.stacks.length; var3++) {
            ItemStack var4 = (ItemStack)var2.get(var3);
            this.stacks[var3] = var4 == null ? null : var4.copy();
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.screenId = var1.readUnsignedByte();
        short var2 = var1.readShort();
        this.stacks = new ItemStack[var2];

        for (int var3 = 0; var3 < var2; var3++) {
            this.stacks[var3] = var1.readItemStack();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.screenId);
        var1.writeShort(this.stacks.length);

        for (ItemStack var5 : this.stacks) {
            var1.writeItemStack(var5);
        }
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onInventory(this);
    }

    @Environment(EnvType.CLIENT)
    public int getScreenId() {
        return this.screenId;
    }

    @Environment(EnvType.CLIENT)
    public ItemStack[] getSlotStacks() {
        return this.stacks;
    }
}

