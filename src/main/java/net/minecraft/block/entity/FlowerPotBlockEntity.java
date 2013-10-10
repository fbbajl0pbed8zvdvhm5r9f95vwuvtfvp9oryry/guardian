package net.minecraft.block.entity;

import net.minecraft.item.Item;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;

public class FlowerPotBlockEntity extends BlockEntity {
    private Item plant;
    private int metadata;

    public FlowerPotBlockEntity() {
    }

    public FlowerPotBlockEntity(Item var1, int var2) {
        this.plant = var1;
        this.metadata = var2;
    }

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putInt("Item", Item.getId(this.plant));
        var1.putInt("Data", this.metadata);
    }

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.plant = Item.byId(var1.getInt("Item"));
        this.metadata = var1.getInt("Data");
    }

    @Override
    public Packet createUpdatePacket() {
        NbtCompound var1 = new NbtCompound();
        this.writeNbt(var1);
        return new BlockEntityUpdateS2CPacket(this.x, this.y, this.z, 5, var1);
    }

    public void setPlant(Item var1, int var2) {
        this.plant = var1;
        this.metadata = var2;
    }

    public Item getPlant() {
        return this.plant;
    }

    public int getMetadata() {
        return this.metadata;
    }
}

