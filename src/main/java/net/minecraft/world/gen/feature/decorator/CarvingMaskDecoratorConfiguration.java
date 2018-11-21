package net.minecraft.world.gen.feature.decorator;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.world.gen.GenerationStep;

public class CarvingMaskDecoratorConfiguration implements DecoratorConfiguration {
    final GenerationStep.Carving step;
    final float probability;

    public CarvingMaskDecoratorConfiguration(GenerationStep.Carving carving, float f) {
        this.step = carving;
        this.probability = f;
    }

    @Override
    public <T> Dynamic<T> m_60452002(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("step"),
                    dynamicOps.createString(this.step.toString()),
                    dynamicOps.createString("probability"),
                    dynamicOps.createFloat(this.probability)
                )
            )
        );
    }

    public static CarvingMaskDecoratorConfiguration m_87139900(Dynamic<?> dynamic) {
        GenerationStep.Carving carving = GenerationStep.Carving.valueOf(dynamic.getString("step", ""));
        float f = dynamic.getFloat("probability", 0.0F);
        return new CarvingMaskDecoratorConfiguration(carving, f);
    }
}

