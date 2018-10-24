package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import net.minecraft.world.gen.Configuration;

public class IcePatchConfiguration implements Configuration {
    public final int radius;

    public IcePatchConfiguration(int i) {
        this.radius = i;
    }

    public static <T> IcePatchConfiguration m_74188060(Dynamic<T> dynamic) {
        int i = dynamic.getInt("radius", 0);
        return new IcePatchConfiguration(i);
    }
}

