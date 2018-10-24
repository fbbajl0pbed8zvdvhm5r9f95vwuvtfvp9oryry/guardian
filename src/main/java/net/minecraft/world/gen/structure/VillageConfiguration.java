package net.minecraft.world.gen.structure;

import com.mojang.datafixers.Dynamic;
import net.minecraft.world.gen.Configuration;

public class VillageConfiguration implements Configuration {
    public final int size;
    public final VillagePieces.Variant variant;

    public VillageConfiguration(int i, VillagePieces.Variant variant) {
        this.size = i;
        this.variant = variant;
    }

    public static <T> VillageConfiguration m_9197552(Dynamic<T> dynamic) {
        int i = dynamic.getInt("size_modifier", 0);
        VillagePieces.Variant variant = VillagePieces.Variant.m_4096331(dynamic.getString("type", ""));
        return new VillageConfiguration(i, variant);
    }
}

