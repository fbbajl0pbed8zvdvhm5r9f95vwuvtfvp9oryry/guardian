package net.minecraft.world.level.levelgen.placement;

import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.configurations.DecoratorConfiguration;

public class FrequencyWithExtraChanceDecoratorConfiguration implements DecoratorConfiguration {
    public static final Codec<FrequencyWithExtraChanceDecoratorConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.INT.fieldOf("count").forGetter((frequencyWithExtraChanceDecoratorConfiguration) -> {
            return frequencyWithExtraChanceDecoratorConfiguration.count;
        }), Codec.FLOAT.fieldOf("extra_chance").forGetter((frequencyWithExtraChanceDecoratorConfiguration) -> {
            return frequencyWithExtraChanceDecoratorConfiguration.extraChance;
        }), Codec.INT.fieldOf("extra_count").forGetter((frequencyWithExtraChanceDecoratorConfiguration) -> {
            return frequencyWithExtraChanceDecoratorConfiguration.extraCount;
        })).apply(instance, (Function3)(FrequencyWithExtraChanceDecoratorConfiguration::new));
    });
    public final int count;
    public final float extraChance;
    public final int extraCount;

    public FrequencyWithExtraChanceDecoratorConfiguration(int i, float f, int j) {
        this.count = i;
        this.extraChance = f;
        this.extraCount = j;
    }
}

