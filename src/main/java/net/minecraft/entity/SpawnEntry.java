package net.minecraft.entity;

import net.minecraft.util.collection.Weight;

public class SpawnEntry extends Weight {
    public Class type;
    public int minGroupSize;
    public int maxGroupSize;

    public SpawnEntry(Class var1, int var2, int var3, int var4) {
        super(var2);
        this.type = var1;
        this.minGroupSize = var3;
        this.maxGroupSize = var4;
    }

    @Override
    public String toString() {
        return this.type.getSimpleName() + "*(" + this.minGroupSize + "-" + this.maxGroupSize + "):" + this.weight;
    }
}

