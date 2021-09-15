package net.minecraft.world.level.levelgen.placement;

import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.configurations.DecoratorConfiguration;

public class SurfaceRelativeThresholdConfiguration implements DecoratorConfiguration {
    public static final Codec<SurfaceRelativeThresholdConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Heightmap.Types.CODEC.fieldOf("heightmap").forGetter((surfaceRelativeThresholdConfiguration) -> {
            return surfaceRelativeThresholdConfiguration.heightmap;
        }), Codec.INT.optionalFieldOf("min_inclusive", Integer.MIN_VALUE).forGetter((surfaceRelativeThresholdConfiguration) -> {
            return surfaceRelativeThresholdConfiguration.minInclusive;
        }), Codec.INT.optionalFieldOf("max_inclusive", Integer.MAX_VALUE).forGetter((surfaceRelativeThresholdConfiguration) -> {
            return surfaceRelativeThresholdConfiguration.maxInclusive;
        })).apply(instance, (Function3)(SurfaceRelativeThresholdConfiguration::new));
    });
    public final Heightmap.Types heightmap;
    public final int minInclusive;
    public final int maxInclusive;

    public SurfaceRelativeThresholdConfiguration(Heightmap.Types types, int i, int j) {
        this.heightmap = types;
        this.minInclusive = i;
        this.maxInclusive = j;
    }
}

