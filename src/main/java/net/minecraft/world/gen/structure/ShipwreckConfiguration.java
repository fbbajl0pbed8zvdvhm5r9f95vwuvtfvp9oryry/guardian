package net.minecraft.world.gen.structure;

import net.minecraft.world.gen.Configuration;

public class ShipwreckConfiguration implements Configuration {
    public final boolean beached;

    public ShipwreckConfiguration(boolean bl) {
        this.beached = bl;
    }
}

