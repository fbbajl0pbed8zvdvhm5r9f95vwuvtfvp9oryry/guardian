package net.minecraft.block.sapling;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.FeatureConfiguration;
import net.minecraft.world.gen.feature.LargeOakTreeFeature;
import net.minecraft.world.gen.feature.TreeFeature;

public class OakTreeGenerator extends TreeGenerator {
    @Nullable
    @Override
    protected AbstractTreeFeature<FeatureConfiguration> pickTree(Random random) {
        return random.nextInt(10) == 0 ? new LargeOakTreeFeature(true) : new TreeFeature(true);
    }
}

