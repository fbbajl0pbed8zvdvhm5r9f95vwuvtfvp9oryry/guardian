package net.minecraft.block.sapling;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.DarkOakTreeFeature;
import net.minecraft.world.gen.feature.FeatureConfiguration;

public class DarkOakTreeGenerator extends GiantTreeGenerator {
    @Nullable
    @Override
    protected AbstractTreeFeature<FeatureConfiguration> pickTree(Random random) {
        return null;
    }

    @Nullable
    @Override
    protected AbstractTreeFeature<FeatureConfiguration> pickGiantTree(Random random) {
        return new DarkOakTreeFeature(true);
    }
}

