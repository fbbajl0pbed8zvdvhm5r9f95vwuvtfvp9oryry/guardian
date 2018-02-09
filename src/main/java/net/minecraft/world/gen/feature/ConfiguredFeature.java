package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.decorator.DecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;

public class ConfiguredFeature<F extends Configuration, D extends DecoratorConfiguration> extends Feature<FeatureConfiguration> {
    protected final Feature<F> feature;
    protected final F config;
    protected final FeatureDecorator<D> decorator;
    protected final D decoratorConfig;

    public ConfiguredFeature(Feature<F> feature, F configuration, FeatureDecorator<D> featureDecorator, D decoratorConfiguration) {
        this.config = configuration;
        this.decoratorConfig = decoratorConfiguration;
        this.decorator = featureDecorator;
        this.feature = feature;
    }

    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        FeatureConfiguration featureConfiguration
    ) {
        return this.decorator.place(worldAccess, chunkGenerator, random, blockPos, this.decoratorConfig, this.feature, this.config);
    }

    @Override
    public String toString() {
        return String.format("< %s [%s | %s] >", this.getClass().getSimpleName(), this.decorator, this.feature);
    }

    public Feature<F> getFeature() {
        return this.feature;
    }
}

