package net.minecraft.block.entity;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

public class JukeboxBlockEntity extends BlockEntity {
    public ItemStack field_5001;

    @Override
    public void fromNbt(NbtCompound var1) {
        super.fromNbt(var1);
        if (var1.contains("RecordItem")) {
            this.field_5001 = ItemStack.fromNbt(var1.getCompound("RecordItem"));
        } else {
            this.field_5001 = new ItemStack(var1.getInt("Record"), 1, 0);
        }
    }

    @Override
    public void toNbt(NbtCompound var1) {
        super.toNbt(var1);
        if (this.field_5001 != null) {
            var1.put("RecordItem", this.field_5001.toNbt(new NbtCompound()));
            var1.putInt("Record", this.field_5001.id);
        }
    }
}

