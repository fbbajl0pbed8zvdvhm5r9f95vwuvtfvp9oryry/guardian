package net.minecraft.block.sapling;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.BirchTreeFeature;
import net.minecraft.world.gen.feature.FeatureConfiguration;

public class BirchTreeGenerator extends TreeGenerator {
    @Nullable
    @Override
    protected AbstractTreeFeature<FeatureConfiguration> pickTree(Random random) {
        return new BirchTreeFeature(true, false);
    }
}

