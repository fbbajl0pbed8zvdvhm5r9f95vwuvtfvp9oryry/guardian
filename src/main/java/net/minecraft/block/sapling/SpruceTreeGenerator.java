package net.minecraft.block.sapling;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.FeatureConfiguration;
import net.minecraft.world.gen.feature.GiantSpruceTreeFeature;
import net.minecraft.world.gen.feature.SpruceTreeFeature;

public class SpruceTreeGenerator extends GiantTreeGenerator {
    @Nullable
    @Override
    protected AbstractTreeFeature<FeatureConfiguration> pickTree(Random random) {
        return new SpruceTreeFeature(true);
    }

    @Nullable
    @Override
    protected AbstractTreeFeature<FeatureConfiguration> pickGiantTree(Random random) {
        return new GiantSpruceTreeFeature(false, random.nextBoolean());
    }
}

