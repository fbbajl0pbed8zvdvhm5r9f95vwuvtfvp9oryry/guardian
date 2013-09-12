package net.minecraft.block;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

public class JukeboxBlock__JukeboxBlockEntity extends BlockEntity {
    private ItemStack record;

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        if (var1.contains("RecordItem", 10)) {
            this.setRecord(ItemStack.fromNbt(var1.getCompound("RecordItem")));
        } else if (var1.getInt("Record") > 0) {
            this.setRecord(new ItemStack(Item.byId(var1.getInt("Record")), 1, 0));
        }
    }

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        if (this.getRecord() != null) {
            var1.putCompound("RecordItem", this.getRecord().writeNbt(new NbtCompound()));
            var1.putInt("Record", Item.getId(this.getRecord().getItem()));
        }
    }

    public ItemStack getRecord() {
        return this.record;
    }

    public void setRecord(ItemStack var1) {
        this.record = var1;
        this.markDirty();
    }
}

