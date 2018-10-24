package net.minecraft.block.sapling;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.FlowerConfiguration;
import net.minecraft.world.gen.feature.GiantJungleTreeFeature;
import net.minecraft.world.gen.feature.TreeFeature;

public class JungleTreeGenerator extends GiantTreeGenerator {
    @Nullable
    @Override
    protected AbstractTreeFeature<FlowerConfiguration> pickTree(Random random) {
        return new TreeFeature(
            FlowerConfiguration::m_09962017, true, 4 + random.nextInt(7), Blocks.JUNGLE_LOG.defaultState(), Blocks.JUNGLE_LEAVES.defaultState(), false
        );
    }

    @Nullable
    @Override
    protected AbstractTreeFeature<FlowerConfiguration> pickGiantTree(Random random) {
        return new GiantJungleTreeFeature(FlowerConfiguration::m_09962017, true, 10, 20, Blocks.JUNGLE_LOG.defaultState(), Blocks.JUNGLE_LEAVES.defaultState());
    }
}

