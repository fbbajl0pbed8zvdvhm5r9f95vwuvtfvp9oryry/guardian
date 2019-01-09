package net.minecraft.world.gen.feature;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.world.gen.Configuration;

public class SeaPicleConfiguration implements Configuration {
    public final int count;

    public SeaPicleConfiguration(int i) {
        this.count = i;
    }

    @Override
    public <T> Dynamic<T> m_80269572(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("count"), dynamicOps.createInt(this.count))));
    }

    public static <T> SeaPicleConfiguration m_64642886(Dynamic<T> dynamic) {
        int i = dynamic.get("count").asInt(0);
        return new SeaPicleConfiguration(i);
    }
}

