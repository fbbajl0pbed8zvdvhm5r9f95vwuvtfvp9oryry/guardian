package net.minecraft.block.sapling;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.DarkOakTreeFeature;
import net.minecraft.world.gen.feature.FlowerConfiguration;

public class DarkOakTreeGenerator extends GiantTreeGenerator {
    @Nullable
    @Override
    protected AbstractTreeFeature<FlowerConfiguration> pickTree(Random random) {
        return null;
    }

    @Nullable
    @Override
    protected AbstractTreeFeature<FlowerConfiguration> pickGiantTree(Random random) {
        return new DarkOakTreeFeature(FlowerConfiguration::m_09962017, true);
    }
}

