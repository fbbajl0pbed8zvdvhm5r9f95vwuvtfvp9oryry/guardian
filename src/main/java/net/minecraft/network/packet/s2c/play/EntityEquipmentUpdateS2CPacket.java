package net.minecraft.network.packet.s2c.play;

import java.io.DataInput;
import java.io.DataOutput;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class EntityEquipmentUpdateS2CPacket extends Packet {
    public int entityId;
    public int equipmentSlot;
    private ItemStack stack;

    public EntityEquipmentUpdateS2CPacket() {
    }

    public EntityEquipmentUpdateS2CPacket(int var1, int var2, ItemStack var3) {
        this.entityId = var1;
        this.equipmentSlot = var2;
        this.stack = var3 == null ? null : var3.copy();
    }

    @Override
    public void read(DataInput var1) {
        this.entityId = var1.readInt();
        this.equipmentSlot = var1.readShort();
        this.stack = readStack(var1);
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeInt(this.entityId);
        var1.writeShort(this.equipmentSlot);
        writeStack(this.stack, var1);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onEntityEquipmentUpdate(this);
    }

    @Override
    public int getSize() {
        return 8;
    }

    @Environment(EnvType.CLIENT)
    public ItemStack getStack() {
        return this.stack;
    }

    @Override
    public boolean targetsEntity() {
        return true;
    }

    @Override
    public boolean targetsSameEntity(Packet var1) {
        EntityEquipmentUpdateS2CPacket var2 = (EntityEquipmentUpdateS2CPacket)var1;
        return var2.entityId == this.entityId && var2.equipmentSlot == this.equipmentSlot;
    }
}

