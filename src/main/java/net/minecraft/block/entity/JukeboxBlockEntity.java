package net.minecraft.block.entity;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

public class JukeboxBlockEntity extends BlockEntity {
    private ItemStack field_5001;

    @Override
    public void fromNbt(NbtCompound var1) {
        super.fromNbt(var1);
        if (var1.contains("RecordItem")) {
            this.method_4783(ItemStack.fromNbt(var1.getCompound("RecordItem")));
        } else if (var1.getInt("Record") > 0) {
            this.method_4783(new ItemStack(var1.getInt("Record"), 1, 0));
        }
    }

    @Override
    public void toNbt(NbtCompound var1) {
        super.toNbt(var1);
        if (this.method_4782() != null) {
            var1.put("RecordItem", this.method_4782().toNbt(new NbtCompound()));
            var1.putInt("Record", this.method_4782().id);
        }
    }

    public ItemStack method_4782() {
        return this.field_5001;
    }

    public void method_4783(ItemStack var1) {
        this.field_5001 = var1;
        this.markDirty();
    }
}

