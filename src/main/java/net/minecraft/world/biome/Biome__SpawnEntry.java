package net.minecraft.world.biome;

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.WeightedPicker__Entry;

public class Biome__SpawnEntry extends WeightedPicker__Entry {
    public Class<? extends MobEntity> type;
    public int minGroupSize;
    public int maxGroupSize;

    public Biome__SpawnEntry(Class<? extends MobEntity> var1, int var2, int var3, int var4) {
        super(var2);
        this.type = var1;
        this.minGroupSize = var3;
        this.maxGroupSize = var4;
    }
}

