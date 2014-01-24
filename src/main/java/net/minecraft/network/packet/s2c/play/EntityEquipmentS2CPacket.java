package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class EntityEquipmentS2CPacket extends Packet {
    private int id;
    private int slot;
    private ItemStack item;

    public EntityEquipmentS2CPacket() {
    }

    public EntityEquipmentS2CPacket(int var1, int var2, ItemStack var3) {
        this.id = var1;
        this.slot = var2;
        this.item = var3 == null ? null : var3.copy();
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
        this.slot = var1.readShort();
        this.item = var1.readItem();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
        var1.writeShort(this.slot);
        var1.writeItem(this.item);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleEntityEquipment(this);
    }

    @Environment(EnvType.CLIENT)
    public ItemStack getItem() {
        return this.item;
    }

    @Override
    public String asString() {
        return String.format("entity=%d, slot=%d, item=%s", this.id, this.slot, this.item);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public int getEquipmentSlot() {
        return this.slot;
    }
}

