package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import net.minecraft.world.level.levelgen.feature.configurations.DecoratorConfiguration;

public class DepthAverageConfigation implements DecoratorConfiguration {
    public static final Codec<DepthAverageConfigation> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.INT.fieldOf("baseline").forGetter((depthAverageConfigation) -> {
            return depthAverageConfigation.baseline;
        }), Codec.INT.fieldOf("spread").forGetter((depthAverageConfigation) -> {
            return depthAverageConfigation.spread;
        })).apply(instance, (BiFunction)(DepthAverageConfigation::new));
    });
    public final int baseline;
    public final int spread;

    public DepthAverageConfigation(int i, int j) {
        this.baseline = i;
        this.spread = j;
    }
}

