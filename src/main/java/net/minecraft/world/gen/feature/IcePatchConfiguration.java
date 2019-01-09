package net.minecraft.world.gen.feature;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.world.gen.Configuration;

public class IcePatchConfiguration implements Configuration {
    public final int radius;

    public IcePatchConfiguration(int i) {
        this.radius = i;
    }

    @Override
    public <T> Dynamic<T> m_80269572(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("radius"), dynamicOps.createInt(this.radius))));
    }

    public static <T> IcePatchConfiguration m_74188060(Dynamic<T> dynamic) {
        int i = dynamic.get("radius").asInt(0);
        return new IcePatchConfiguration(i);
    }
}

