package net.minecraft.world.gen.feature;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.world.gen.Configuration;

public class LiquidPocketConfiguration implements Configuration {
    public final boolean avoidAir;

    public LiquidPocketConfiguration(boolean bl) {
        this.avoidAir = bl;
    }

    @Override
    public <T> Dynamic<T> m_80269572(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("inside_rock"), dynamicOps.createBoolean(this.avoidAir))));
    }

    public static <T> LiquidPocketConfiguration m_19137693(Dynamic<T> dynamic) {
        boolean bl = dynamic.get("inside_rock").asBoolean(false);
        return new LiquidPocketConfiguration(bl);
    }
}

