package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.world.gen.feature.AbstractTreeFeature;

class ForestBiome__1033204 extends MutatedBiome {
    ForestBiome__1033204(ForestBiome var1, int var2, Biome var3) {
        super(var2, var3);
        this.forestBiome = var1;
    }

    @Override
    public AbstractTreeFeature pickTree(Random var1) {
        return var1.nextBoolean() ? ForestBiome.TALL_BIRCH_TREE : ForestBiome.BIRCH_TREE;
    }
}

