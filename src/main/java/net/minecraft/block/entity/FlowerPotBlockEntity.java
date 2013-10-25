package net.minecraft.block.entity;

import net.minecraft.item.Item;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;

public class FlowerPotBlockEntity extends BlockEntity {
    private Item item;
    private int data;

    public FlowerPotBlockEntity() {
    }

    public FlowerPotBlockEntity(Item var1, int var2) {
        this.item = var1;
        this.data = var2;
    }

    @Override
    public void toNbt(NbtCompound var1) {
        super.toNbt(var1);
        var1.putInt("Item", Item.getRawId(this.item));
        var1.putInt("Data", this.data);
    }

    @Override
    public void fromNbt(NbtCompound var1) {
        super.fromNbt(var1);
        this.item = Item.byRawId(var1.getInt("Item"));
        this.data = var1.getInt("Data");
    }

    @Override
    public Packet getPacket() {
        NbtCompound var1 = new NbtCompound();
        this.toNbt(var1);
        return new BlockEntityUpdateS2CPacket(this.x, this.y, this.z, 5, var1);
    }

    public void setFlower(Item var1, int var2) {
        this.item = var1;
        this.data = var2;
    }

    public Item getItem() {
        return this.item;
    }

    public int getData() {
        return this.data;
    }
}

