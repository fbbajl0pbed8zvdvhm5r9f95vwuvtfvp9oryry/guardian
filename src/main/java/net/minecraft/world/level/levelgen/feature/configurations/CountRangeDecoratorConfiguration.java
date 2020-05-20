package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function4;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public class CountRangeDecoratorConfiguration implements DecoratorConfiguration {
    public static final Codec<CountRangeDecoratorConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.INT.fieldOf("count").forGetter((countRangeDecoratorConfiguration) -> {
            return countRangeDecoratorConfiguration.count;
        }), Codec.INT.fieldOf("bottom_offset").withDefault((int)0).forGetter((countRangeDecoratorConfiguration) -> {
            return countRangeDecoratorConfiguration.bottomOffset;
        }), Codec.INT.fieldOf("top_offset").withDefault((int)0).forGetter((countRangeDecoratorConfiguration) -> {
            return countRangeDecoratorConfiguration.topOffset;
        }), Codec.INT.fieldOf("maximum").withDefault((int)0).forGetter((countRangeDecoratorConfiguration) -> {
            return countRangeDecoratorConfiguration.maximum;
        })).apply(instance, (Function4)(CountRangeDecoratorConfiguration::new));
    });
    public final int count;
    public final int bottomOffset;
    public final int topOffset;
    public final int maximum;

    public CountRangeDecoratorConfiguration(int i, int j, int k, int l) {
        this.count = i;
        this.bottomOffset = j;
        this.topOffset = k;
        this.maximum = l;
    }
}

