package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import net.minecraft.world.gen.Configuration;

public class SeaPicleConfiguration implements Configuration {
    public final int count;

    public SeaPicleConfiguration(int i) {
        this.count = i;
    }

    public static <T> SeaPicleConfiguration m_64642886(Dynamic<T> dynamic) {
        int i = dynamic.getInt("count", 0);
        return new SeaPicleConfiguration(i);
    }
}

