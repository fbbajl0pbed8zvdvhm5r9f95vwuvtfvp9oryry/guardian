package net.minecraft.world.biome;

import net.minecraft.entity.SpawnEntry;
import net.minecraft.entity.passive.HorseBaseEntity;

public class PlainsBiome extends Biome {
    protected PlainsBiome(int var1) {
        super(var1);
        this.passiveEntries.add(new SpawnEntry(HorseBaseEntity.class, 5, 2, 6));
        this.biomeDecorator.treesPerChunk = -999;
        this.biomeDecorator.flowersPerChunk = 4;
        this.biomeDecorator.grassPerChunk = 10;
    }
}

