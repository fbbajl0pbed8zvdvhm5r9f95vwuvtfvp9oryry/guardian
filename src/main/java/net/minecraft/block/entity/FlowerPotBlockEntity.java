package net.minecraft.block.entity;

import net.minecraft.item.Item;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.util.Identifier;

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
        Identifier var2 = (Identifier)Item.REGISTRY.getIdentifier(this.item);
        var1.putString("Item", var2 == null ? "" : var2.toString());
        var1.putInt("Data", this.data);
    }

    @Override
    public void fromNbt(NbtCompound var1) {
        super.fromNbt(var1);
        if (var1.contains("Item", 8)) {
            this.item = Item.getFromId(var1.getString("Item"));
        } else {
            this.item = Item.byRawId(var1.getInt("Item"));
        }

        this.data = var1.getInt("Data");
    }

    @Override
    public Packet getPacket() {
        NbtCompound var1 = new NbtCompound();
        this.toNbt(var1);
        var1.remove("Item");
        var1.putInt("Item", Item.getRawId(this.item));
        return new BlockEntityUpdateS2CPacket(this.pos, 5, var1);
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

