package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import net.minecraft.world.gen.GenerationStep;

public class CarvingMaskDecoratorConfiguration implements DecoratorConfiguration {
    final GenerationStep.Carving step;
    final float probability;

    public CarvingMaskDecoratorConfiguration(GenerationStep.Carving carving, float f) {
        this.step = carving;
        this.probability = f;
    }

    public static CarvingMaskDecoratorConfiguration m_87139900(Dynamic<?> dynamic) {
        GenerationStep.Carving carving = GenerationStep.Carving.valueOf(dynamic.getString("step", ""));
        float f = dynamic.getFloat("probability", 0.0F);
        return new CarvingMaskDecoratorConfiguration(carving, f);
    }
}

