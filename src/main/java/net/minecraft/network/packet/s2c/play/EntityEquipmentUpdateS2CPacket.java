package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class EntityEquipmentUpdateS2CPacket extends Packet {
    private int id;
    private int slot;
    private ItemStack stack;

    public EntityEquipmentUpdateS2CPacket() {
    }

    public EntityEquipmentUpdateS2CPacket(int var1, int var2, ItemStack var3) {
        this.id = var1;
        this.slot = var2;
        this.stack = var3 == null ? null : var3.copy();
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readInt();
        this.slot = var1.readShort();
        this.stack = var1.readItemStack();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.id);
        var1.writeShort(this.slot);
        var1.writeItemStack(this.stack);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onEquipmentUpdate(this);
    }

    @Environment(EnvType.CLIENT)
    public ItemStack getStack() {
        return this.stack;
    }

    @Override
    public String dataToString() {
        return String.format("entity=%d, slot=%d, item=%s", this.id, this.slot, this.stack);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public int getSlot() {
        return this.slot;
    }
}

