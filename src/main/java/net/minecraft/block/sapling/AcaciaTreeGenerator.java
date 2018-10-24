package net.minecraft.block.sapling;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.AcaciaTreeFeature;
import net.minecraft.world.gen.feature.FlowerConfiguration;

public class AcaciaTreeGenerator extends TreeGenerator {
    @Nullable
    @Override
    protected AbstractTreeFeature<FlowerConfiguration> pickTree(Random random) {
        return new AcaciaTreeFeature(FlowerConfiguration::m_09962017, true);
    }
}

