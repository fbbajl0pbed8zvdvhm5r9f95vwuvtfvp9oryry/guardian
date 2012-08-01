package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketHandler;

public class EntityEquipmentPacket extends Packet {
    public int id;
    public int slot;
    private ItemStack item;

    public EntityEquipmentPacket() {
    }

    public EntityEquipmentPacket(int var1, int var2, ItemStack var3) {
        this.id = var1;
        this.slot = var2;
        this.item = var3 == null ? null : var3.copy();
    }

    @Override
    public void read(DataInputStream var1) {
        this.id = var1.readInt();
        this.slot = var1.readShort();
        this.item = readItem(var1);
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeInt(this.id);
        var1.writeShort(this.slot);
        writeItem(this.item, var1);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleEntityEquipment(this);
    }

    @Override
    public int getSize() {
        return 8;
    }

    @Environment(EnvType.CLIENT)
    public ItemStack getItem() {
        return this.item;
    }

    @Override
    public boolean checkForDuplicates() {
        return true;
    }

    @Override
    public boolean is(Packet var1) {
        EntityEquipmentPacket var2 = (EntityEquipmentPacket)var1;
        return var2.id == this.id && var2.slot == this.slot;
    }
}

