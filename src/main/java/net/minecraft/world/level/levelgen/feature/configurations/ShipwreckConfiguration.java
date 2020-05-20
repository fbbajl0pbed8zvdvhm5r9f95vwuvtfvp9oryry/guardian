package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;

public class ShipwreckConfiguration implements FeatureConfiguration {
    public static final Codec<ShipwreckConfiguration> CODEC;
    public final boolean isBeached;

    public ShipwreckConfiguration(boolean bl) {
        this.isBeached = bl;
    }

    static {
        CODEC = Codec.BOOL.fieldOf("is_beached").withDefault((Object)false).xmap(ShipwreckConfiguration::new, (shipwreckConfiguration) -> {
            return shipwreckConfiguration.isBeached;
        }).codec();
    }
}

