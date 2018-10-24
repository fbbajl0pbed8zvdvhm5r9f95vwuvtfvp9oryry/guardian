package net.minecraft.block.sapling;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.FlowerConfiguration;
import net.minecraft.world.gen.feature.GiantSpruceTreeFeature;
import net.minecraft.world.gen.feature.SpruceTreeFeature;

public class SpruceTreeGenerator extends GiantTreeGenerator {
    @Nullable
    @Override
    protected AbstractTreeFeature<FlowerConfiguration> pickTree(Random random) {
        return new SpruceTreeFeature(FlowerConfiguration::m_09962017, true);
    }

    @Nullable
    @Override
    protected AbstractTreeFeature<FlowerConfiguration> pickGiantTree(Random random) {
        return new GiantSpruceTreeFeature(FlowerConfiguration::m_09962017, false, random.nextBoolean());
    }
}

