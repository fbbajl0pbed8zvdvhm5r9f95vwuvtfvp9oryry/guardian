package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import net.minecraft.util.valueproviders.IntProvider;

public class ScatterDecoratorConfiguration implements DecoratorConfiguration {
    public static final Codec<ScatterDecoratorConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(IntProvider.codec(-16, 16).fieldOf("xz_spread").forGetter((scatterDecoratorConfiguration) -> {
            return scatterDecoratorConfiguration.xzSpread;
        }), IntProvider.codec(-16, 16).fieldOf("y_spread").forGetter((scatterDecoratorConfiguration) -> {
            return scatterDecoratorConfiguration.ySpread;
        })).apply(instance, (BiFunction)(ScatterDecoratorConfiguration::new));
    });
    public final IntProvider xzSpread;
    public final IntProvider ySpread;

    public ScatterDecoratorConfiguration(IntProvider intProvider, IntProvider intProvider2) {
        this.xzSpread = intProvider;
        this.ySpread = intProvider2;
    }
}

