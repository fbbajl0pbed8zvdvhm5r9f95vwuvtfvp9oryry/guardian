package net.minecraft.world.biome;

import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;

public class StoneBeachBiome extends Biome {
    protected StoneBeachBiome(int var1) {
        super(var1);
        this.passiveEntries.add(new Biome__SpawnEntry(HorseBaseEntity.class, 5, 2, 6));
        this.decorator.treeAttempts = -999;
        this.decorator.flowerAttempts = 4;
        this.decorator.grassAttempts = 10;
    }
}

