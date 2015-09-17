package net.minecraft.block.entity;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;

public class ComparatorBlockEntity extends BlockEntity {
    private int outputSignal;

    @Override
    public void writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        nbtCompound.putInt("OutputSignal", this.outputSignal);
    }

    @Override
    public void readNbt(MinecraftServer minecraftServer, NbtCompound nbtCompound) {
        super.readNbt(minecraftServer, nbtCompound);
        this.outputSignal = nbtCompound.getInt("OutputSignal");
    }

    public int getOutputSignal() {
        return this.outputSignal;
    }

    public void setOutputSignal(int i) {
        this.outputSignal = i;
    }
}

