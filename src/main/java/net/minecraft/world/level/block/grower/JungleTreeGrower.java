package net.minecraft.world.level.block.grower;

import java.util.Random;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

public class JungleTreeGrower extends AbstractMegaTreeGrower {
    protected ConfiguredFeature<?, ?> getConfiguredFeature(Random random, boolean bl) {
        return TreeFeatures.JUNGLE_TREE_NO_VINE;
    }

    protected ConfiguredFeature<?, ?> getConfiguredMegaFeature(Random random) {
        return TreeFeatures.MEGA_JUNGLE_TREE;
    }
}

