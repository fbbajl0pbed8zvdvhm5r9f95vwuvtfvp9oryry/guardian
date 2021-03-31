package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function9;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.IntProvider;

public class LargeDripstoneConfiguration implements FeatureConfiguration {
    public static final Codec<LargeDripstoneConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.intRange(1, 512).fieldOf("floor_to_ceiling_search_range").orElse(30).forGetter((largeDripstoneConfiguration) -> {
            return largeDripstoneConfiguration.floorToCeilingSearchRange;
        }), IntProvider.codec(1, 60).fieldOf("column_radius").forGetter((largeDripstoneConfiguration) -> {
            return largeDripstoneConfiguration.columnRadius;
        }), FloatProvider.codec(0.0F, 20.0F).fieldOf("height_scale").forGetter((largeDripstoneConfiguration) -> {
            return largeDripstoneConfiguration.heightScale;
        }), Codec.floatRange(0.1F, 1.0F).fieldOf("max_column_radius_to_cave_height_ratio").forGetter((largeDripstoneConfiguration) -> {
            return largeDripstoneConfiguration.maxColumnRadiusToCaveHeightRatio;
        }), FloatProvider.codec(0.1F, 10.0F).fieldOf("stalactite_bluntness").forGetter((largeDripstoneConfiguration) -> {
            return largeDripstoneConfiguration.stalactiteBluntness;
        }), FloatProvider.codec(0.1F, 10.0F).fieldOf("stalagmite_bluntness").forGetter((largeDripstoneConfiguration) -> {
            return largeDripstoneConfiguration.stalagmiteBluntness;
        }), FloatProvider.codec(0.0F, 2.0F).fieldOf("wind_speed").forGetter((largeDripstoneConfiguration) -> {
            return largeDripstoneConfiguration.windSpeed;
        }), Codec.intRange(0, 100).fieldOf("min_radius_for_wind").forGetter((largeDripstoneConfiguration) -> {
            return largeDripstoneConfiguration.minRadiusForWind;
        }), Codec.floatRange(0.0F, 5.0F).fieldOf("min_bluntness_for_wind").forGetter((largeDripstoneConfiguration) -> {
            return largeDripstoneConfiguration.minBluntnessForWind;
        })).apply(instance, (Function9)(LargeDripstoneConfiguration::new));
    });
    public final int floorToCeilingSearchRange;
    public final IntProvider columnRadius;
    public final FloatProvider heightScale;
    public final float maxColumnRadiusToCaveHeightRatio;
    public final FloatProvider stalactiteBluntness;
    public final FloatProvider stalagmiteBluntness;
    public final FloatProvider windSpeed;
    public final int minRadiusForWind;
    public final float minBluntnessForWind;

    public LargeDripstoneConfiguration(int i, IntProvider intProvider, FloatProvider floatProvider, float f, FloatProvider floatProvider2, FloatProvider floatProvider3, FloatProvider floatProvider4, int j, float g) {
        this.floorToCeilingSearchRange = i;
        this.columnRadius = intProvider;
        this.heightScale = floatProvider;
        this.maxColumnRadiusToCaveHeightRatio = f;
        this.stalactiteBluntness = floatProvider2;
        this.stalagmiteBluntness = floatProvider3;
        this.windSpeed = floatProvider4;
        this.minRadiusForWind = j;
        this.minBluntnessForWind = g;
    }
}

