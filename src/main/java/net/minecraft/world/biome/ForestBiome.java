package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.entity.SpawnEntry;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.world.gen.feature.Feature;

public class ForestBiome extends Biome {
    public ForestBiome(int var1) {
        super(var1);
        this.passiveEntries.add(new SpawnEntry(WolfEntity.class, 5, 4, 4));
        this.biomeDecorator.treesPerChunk = 10;
        this.biomeDecorator.grassPerChunk = 2;
    }

    @Override
    public Feature method_3822(Random var1) {
        if (var1.nextInt(5) == 0) {
            return this.field_4632;
        } else {
            return var1.nextInt(10) == 0 ? this.field_4631 : this.JUNGLE_TREE_FEATURE;
        }
    }
}

