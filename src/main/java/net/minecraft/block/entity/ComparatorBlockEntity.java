package net.minecraft.block.entity;

import net.minecraft.nbt.NbtCompound;

public class ComparatorBlockEntity extends BlockEntity {
    private int outputSignal = 0;

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putInt("OutputSignal", this.outputSignal);
    }

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.outputSignal = var1.getInt("OutputSignal");
    }

    public int getOutputSignal() {
        return this.outputSignal;
    }

    public void setOutputSignal(int var1) {
        this.outputSignal = var1;
    }
}

