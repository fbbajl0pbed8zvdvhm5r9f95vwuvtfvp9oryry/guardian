package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import net.minecraft.world.gen.Configuration;

public class EndGatewayConfiguration implements Configuration {
    private final boolean exact;

    public EndGatewayConfiguration(boolean bl) {
        this.exact = bl;
    }

    public boolean isExitExact() {
        return this.exact;
    }

    public static <T> EndGatewayConfiguration m_73333532(Dynamic<T> dynamic) {
        boolean bl = dynamic.getBoolean("exits_at_spawn", false);
        return new EndGatewayConfiguration(bl);
    }
}

