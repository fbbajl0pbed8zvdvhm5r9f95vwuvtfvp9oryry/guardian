package net.minecraft.world.gen.structure;

import com.mojang.datafixers.Dynamic;
import net.minecraft.world.gen.Configuration;

public class ShipwreckConfiguration implements Configuration {
    public final boolean beached;

    public ShipwreckConfiguration(boolean bl) {
        this.beached = bl;
    }

    public static <T> ShipwreckConfiguration m_74544139(Dynamic<T> dynamic) {
        boolean bl = dynamic.getBoolean("is_beached", false);
        return new ShipwreckConfiguration(bl);
    }
}

