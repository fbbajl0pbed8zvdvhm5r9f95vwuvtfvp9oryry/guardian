package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.configurations.DecoratorConfiguration;

public class CarvingMaskDecoratorConfiguration implements DecoratorConfiguration {
    public static final Codec<CarvingMaskDecoratorConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(GenerationStep.Carving.CODEC.fieldOf("step").forGetter((carvingMaskDecoratorConfiguration) -> {
            return carvingMaskDecoratorConfiguration.step;
        }), Codec.FLOAT.fieldOf("probability").forGetter((carvingMaskDecoratorConfiguration) -> {
            return carvingMaskDecoratorConfiguration.probability;
        })).apply(instance, (BiFunction)(CarvingMaskDecoratorConfiguration::new));
    });
    protected final GenerationStep.Carving step;
    protected final float probability;

    public CarvingMaskDecoratorConfiguration(GenerationStep.Carving carving, float f) {
        this.step = carving;
        this.probability = f;
    }
}

