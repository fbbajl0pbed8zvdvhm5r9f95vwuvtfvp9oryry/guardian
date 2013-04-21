package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.world.gen.feature.Feature;

public class ForestBiome extends Biome {
    public ForestBiome(int var1) {
        super(var1);
        this.passiveEntries.add(new Biome__SpawnEntry(WolfEntity.class, 5, 4, 4));
        this.decorator.treeAttempts = 10;
        this.decorator.grassAttempts = 2;
    }

    @Override
    public Feature pickTree(Random var1) {
        if (var1.nextInt(5) == 0) {
            return this.spruceTree;
        } else {
            return var1.nextInt(10) == 0 ? this.largeTree : this.tree;
        }
    }
}

