package net.minecraft.world.gen.feature.decorator;

import net.minecraft.world.gen.GenerationStep;

public class CarvingMaskDecoratorConfiguration implements DecoratorConfiguration {
    final GenerationStep.Carving step;
    final float probability;

    public CarvingMaskDecoratorConfiguration(GenerationStep.Carving carving, float f) {
        this.step = carving;
        this.probability = f;
    }
}

