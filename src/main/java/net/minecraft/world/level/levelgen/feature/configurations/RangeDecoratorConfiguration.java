package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public class RangeDecoratorConfiguration implements DecoratorConfiguration {
    public static final Codec<RangeDecoratorConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.INT.fieldOf("bottom_offset").orElse(0).forGetter((rangeDecoratorConfiguration) -> {
            return rangeDecoratorConfiguration.bottomOffset;
        }), Codec.INT.fieldOf("top_offset").orElse(0).forGetter((rangeDecoratorConfiguration) -> {
            return rangeDecoratorConfiguration.topOffset;
        }), Codec.INT.fieldOf("maximum").orElse(0).forGetter((rangeDecoratorConfiguration) -> {
            return rangeDecoratorConfiguration.maximum;
        })).apply(instance, (Function3)(RangeDecoratorConfiguration::new));
    });
    public final int bottomOffset;
    public final int topOffset;
    public final int maximum;

    public RangeDecoratorConfiguration(int i, int j, int k) {
        this.bottomOffset = i;
        this.topOffset = j;
        this.maximum = k;
    }
}

