package net.minecraft.world.gen.feature;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.world.gen.Configuration;

public class EndGatewayConfiguration implements Configuration {
    private final boolean exact;

    public EndGatewayConfiguration(boolean bl) {
        this.exact = bl;
    }

    public boolean isExitExact() {
        return this.exact;
    }

    @Override
    public <T> Dynamic<T> m_80269572(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("exits_at_spawn"), dynamicOps.createBoolean(this.exact))));
    }

    public static <T> EndGatewayConfiguration m_73333532(Dynamic<T> dynamic) {
        boolean bl = dynamic.get("exits_at_spawn").asBoolean(false);
        return new EndGatewayConfiguration(bl);
    }
}

