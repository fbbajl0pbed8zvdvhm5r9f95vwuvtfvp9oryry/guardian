package net.minecraft.block.entity;

import net.minecraft.nbt.NbtCompound;

public class ComparatorBlockEntity extends BlockEntity {
    private int outputSignal = 0;

    @Override
    public void toNbt(NbtCompound var1) {
        super.toNbt(var1);
        var1.putInt("OutputSignal", this.outputSignal);
    }

    @Override
    public void fromNbt(NbtCompound var1) {
        super.fromNbt(var1);
        this.outputSignal = var1.getInt("OutputSignal");
    }

    public int getOutputSignal() {
        return this.outputSignal;
    }

    public void setOutputSignal(int var1) {
        this.outputSignal = var1;
    }
}

