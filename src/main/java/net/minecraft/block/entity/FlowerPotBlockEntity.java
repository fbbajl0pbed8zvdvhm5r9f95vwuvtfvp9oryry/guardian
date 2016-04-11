package net.minecraft.block.entity;

import javax.annotation.Nullable;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.resource.Identifier;

public class FlowerPotBlockEntity extends BlockEntity {
    private Item plant;
    private int metadata;

    public FlowerPotBlockEntity() {
    }

    public FlowerPotBlockEntity(Item item, int i) {
        this.plant = item;
        this.metadata = i;
    }

    @Override
    public void writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        Identifier identifier = Item.REGISTRY.getKey(this.plant);
        nbtCompound.putString("Item", identifier == null ? "" : identifier.toString());
        nbtCompound.putInt("Data", this.metadata);
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        if (nbtCompound.contains("Item", 8)) {
            this.plant = Item.byKey(nbtCompound.getString("Item"));
        } else {
            this.plant = Item.byId(nbtCompound.getInt("Item"));
        }

        this.metadata = nbtCompound.getInt("Data");
    }

    @Nullable
    @Override
    public Packet<?> createUpdatePacket() {
        NbtCompound nbtCompound = new NbtCompound();
        this.writeNbt(nbtCompound);
        nbtCompound.remove("Item");
        nbtCompound.putInt("Item", Item.getId(this.plant));
        return new BlockEntityUpdateS2CPacket(this.pos, 5, nbtCompound);
    }

    public void setPlant(Item item, int i) {
        this.plant = item;
        this.metadata = i;
    }

    @Nullable
    public ItemStack getPickItem() {
        return this.plant == null ? null : new ItemStack(this.plant, 1, this.metadata);
    }

    @Nullable
    public Item getPlant() {
        return this.plant;
    }

    public int getMetadata() {
        return this.metadata;
    }
}

