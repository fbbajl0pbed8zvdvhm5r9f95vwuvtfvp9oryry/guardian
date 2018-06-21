package net.minecraft.world.gen.feature;

import net.minecraft.world.gen.Configuration;

public class EndGatewayConfiguration implements Configuration {
    private final boolean exact;

    public EndGatewayConfiguration(boolean bl) {
        this.exact = bl;
    }

    public boolean isExitExact() {
        return this.exact;
    }
}

