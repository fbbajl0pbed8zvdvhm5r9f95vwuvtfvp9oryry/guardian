package net.minecraft.block.sapling;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.FeatureConfiguration;
import net.minecraft.world.gen.feature.GiantJungleTreeFeature;
import net.minecraft.world.gen.feature.TreeFeature;

public class JungleTreeGenerator extends GiantTreeGenerator {
    @Nullable
    @Override
    protected AbstractTreeFeature<FeatureConfiguration> pickTree(Random random) {
        return new TreeFeature(
            true, 4 + random.nextInt(7), Blocks.JUNGLE_LOG.defaultState(), Blocks.JUNGLE_LEAVES.defaultState().set(LeavesBlock.CHECK_DECAY, false), false
        );
    }

    @Nullable
    @Override
    protected AbstractTreeFeature<FeatureConfiguration> pickGiantTree(Random random) {
        return new GiantJungleTreeFeature(
            true, 10, 20, Blocks.JUNGLE_LOG.defaultState(), Blocks.JUNGLE_LEAVES.defaultState().set(LeavesBlock.CHECK_DECAY, false)
        );
    }
}

