package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.feature.decorator.DecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;

public class FlowerConfiguration<D extends DecoratorConfiguration> extends ConfiguredFeature<FeatureConfiguration, D> {
    public FlowerConfiguration(FlowerFeature flowerFeature, FeatureDecorator<D> featureDecorator, D decoratorConfiguration) {
        super(flowerFeature, Configuration.NONE, featureDecorator, decoratorConfiguration);
    }

    public BlockState pickFlower(Random random, BlockPos blockPos) {
        return ((FlowerFeature)this.feature).pickFlower(random, blockPos);
    }
}

