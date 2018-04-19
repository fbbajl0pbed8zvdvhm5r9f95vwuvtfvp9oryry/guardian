package net.minecraft.world.gen.carver;

import java.util.BitSet;
import java.util.Random;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.feature.FeatureConfiguration;

public class ConfiguredWorldCarver<C extends Configuration> implements WorldCarver<FeatureConfiguration> {
    private final WorldCarver<C> carver;
    private final C config;

    public ConfiguredWorldCarver(WorldCarver<C> worldCarver, C configuration) {
        this.carver = worldCarver;
        this.config = configuration;
    }

    public boolean isStartChunk(BlockView blockView, Random random, int i, int j, FeatureConfiguration featureConfiguration) {
        return this.carver.isStartChunk(blockView, random, i, j, this.config);
    }

    public boolean carve(WorldAccess worldAccess, Random random, int i, int j, int k, int l, BitSet bitSet, FeatureConfiguration featureConfiguration) {
        return this.carver.carve(worldAccess, random, i, j, k, l, bitSet, this.config);
    }
}

