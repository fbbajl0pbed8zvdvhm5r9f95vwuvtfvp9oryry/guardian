package net.minecraft.world.gen.structure;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.world.gen.Configuration;

public class ShipwreckConfiguration implements Configuration {
    public final boolean beached;

    public ShipwreckConfiguration(boolean bl) {
        this.beached = bl;
    }

    @Override
    public <T> Dynamic<T> m_80269572(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("is_beached"), dynamicOps.createBoolean(this.beached))));
    }

    public static <T> ShipwreckConfiguration m_74544139(Dynamic<T> dynamic) {
        boolean bl = dynamic.get("is_beached").asBoolean(false);
        return new ShipwreckConfiguration(bl);
    }
}

