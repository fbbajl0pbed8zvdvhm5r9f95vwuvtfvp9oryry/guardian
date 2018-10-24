package net.minecraft.block.sapling;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.FlowerConfiguration;
import net.minecraft.world.gen.feature.LargeOakTreeFeature;
import net.minecraft.world.gen.feature.TreeFeature;

public class OakTreeGenerator extends TreeGenerator {
    @Nullable
    @Override
    protected AbstractTreeFeature<FlowerConfiguration> pickTree(Random random) {
        return random.nextInt(10) == 0
            ? new LargeOakTreeFeature(FlowerConfiguration::m_09962017, true)
            : new TreeFeature(FlowerConfiguration::m_09962017, true);
    }
}

