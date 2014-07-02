package net.minecraft.block.entity;

import net.minecraft.item.Item;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.resource.Identifier;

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
        Identifier var2 = (Identifier)Item.REGISTRY.getKey(this.plant);
        var1.putString("Item", var2 == null ? "" : var2.toString());
        var1.putInt("Data", this.metadata);
    }

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        if (var1.contains("Item", 8)) {
            this.plant = Item.byKey(var1.getString("Item"));
        } else {
            this.plant = Item.byId(var1.getInt("Item"));
        }

        this.metadata = var1.getInt("Data");
    }

    @Override
    public Packet createUpdatePacket() {
        NbtCompound var1 = new NbtCompound();
        this.writeNbt(var1);
        var1.remove("Item");
        var1.putInt("Item", Item.getId(this.plant));
        return new BlockEntityUpdateS2CPacket(this.pos, 5, var1);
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

