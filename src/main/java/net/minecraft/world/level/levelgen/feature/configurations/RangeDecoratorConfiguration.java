package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;

public class RangeDecoratorConfiguration implements DecoratorConfiguration, FeatureConfiguration {
    public static final Codec<RangeDecoratorConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(HeightProvider.CODEC.fieldOf("height").forGetter((rangeDecoratorConfiguration) -> {
            return rangeDecoratorConfiguration.height;
        })).apply(instance, (Function)(RangeDecoratorConfiguration::new));
    });
    public final HeightProvider height;

    public RangeDecoratorConfiguration(HeightProvider heightProvider) {
        this.height = heightProvider;
    }
}

