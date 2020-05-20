package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import net.minecraft.world.level.levelgen.feature.configurations.DecoratorConfiguration;

public class FrequencyChanceDecoratorConfiguration implements DecoratorConfiguration {
    public static final Codec<FrequencyChanceDecoratorConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.INT.fieldOf("count").forGetter((frequencyChanceDecoratorConfiguration) -> {
            return frequencyChanceDecoratorConfiguration.count;
        }), Codec.FLOAT.fieldOf("chance").forGetter((frequencyChanceDecoratorConfiguration) -> {
            return frequencyChanceDecoratorConfiguration.chance;
        })).apply(instance, (BiFunction)(FrequencyChanceDecoratorConfiguration::new));
    });
    public final int count;
    public final float chance;

    public FrequencyChanceDecoratorConfiguration(int i, float f) {
        this.count = i;
        this.chance = f;
    }
}

