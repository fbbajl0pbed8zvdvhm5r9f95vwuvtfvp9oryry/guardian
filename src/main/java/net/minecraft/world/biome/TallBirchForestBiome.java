package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.world.gen.feature.AbstractTreeFeature;

public class TallBirchForestBiome extends ForestBiome {
    public TallBirchForestBiome(Biome.Settings settings) {
        super(ForestBiome.Variant.BIRCH, settings);
    }

    @Override
    public AbstractTreeFeature pickTree(Random random) {
        return random.nextBoolean() ? ForestBiome.TALL_BIRCH_TREE : ForestBiome.BIRCH_TREE;
    }
}

