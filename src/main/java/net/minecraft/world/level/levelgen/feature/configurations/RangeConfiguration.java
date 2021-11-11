package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;

public class RangeConfiguration implements FeatureConfiguration {
    public static final Codec<RangeConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(HeightProvider.CODEC.fieldOf("height").forGetter((rangeConfiguration) -> {
            return rangeConfiguration.height;
        })).apply(instance, (Function)(RangeConfiguration::new));
    });
    public final HeightProvider height;

    public RangeConfiguration(HeightProvider heightProvider) {
        this.height = heightProvider;
    }
}

