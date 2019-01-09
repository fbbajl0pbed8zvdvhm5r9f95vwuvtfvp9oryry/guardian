package net.minecraft.world.gen.structure;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.world.gen.Configuration;

public class BuriedTreasureConfiguration implements Configuration {
    public final float probability;

    public BuriedTreasureConfiguration(float f) {
        this.probability = f;
    }

    @Override
    public <T> Dynamic<T> m_80269572(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("probability"), dynamicOps.createFloat(this.probability)))
        );
    }

    public static <T> BuriedTreasureConfiguration m_60693322(Dynamic<T> dynamic) {
        float f = dynamic.get("probability").asFloat(0.0F);
        return new BuriedTreasureConfiguration(f);
    }
}

