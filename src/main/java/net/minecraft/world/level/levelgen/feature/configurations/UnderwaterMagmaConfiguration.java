package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function4;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public class UnderwaterMagmaConfiguration implements FeatureConfiguration {
    public static final Codec<UnderwaterMagmaConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.intRange(0, 128).fieldOf("min_distance_below_surface").orElse(0).forGetter((underwaterMagmaConfiguration) -> {
            return underwaterMagmaConfiguration.minDistanceBelowSurface;
        }), Codec.intRange(0, 512).fieldOf("floor_search_range").forGetter((underwaterMagmaConfiguration) -> {
            return underwaterMagmaConfiguration.floorSearchRange;
        }), Codec.intRange(0, 64).fieldOf("placement_radius_around_floor").forGetter((underwaterMagmaConfiguration) -> {
            return underwaterMagmaConfiguration.placementRadiusAroundFloor;
        }), Codec.floatRange(0.0F, 1.0F).fieldOf("placement_probability_per_valid_position").forGetter((underwaterMagmaConfiguration) -> {
            return underwaterMagmaConfiguration.placementProbabilityPerValidPosition;
        })).apply(instance, (Function4)(UnderwaterMagmaConfiguration::new));
    });
    public final int minDistanceBelowSurface;
    public final int floorSearchRange;
    public final int placementRadiusAroundFloor;
    public final float placementProbabilityPerValidPosition;

    public UnderwaterMagmaConfiguration(int i, int j, int k, float f) {
        this.minDistanceBelowSurface = i;
        this.floorSearchRange = j;
        this.placementRadiusAroundFloor = k;
        this.placementProbabilityPerValidPosition = f;
    }
}

