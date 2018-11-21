package net.minecraft.world.gen.structure;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.world.gen.Configuration;

public class VillageConfiguration implements Configuration {
    public final int size;
    public final VillagePieces.Variant variant;

    public VillageConfiguration(int i, VillagePieces.Variant variant) {
        this.size = i;
        this.variant = variant;
    }

    @Override
    public <T> Dynamic<T> m_80269572(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("size_modifier"),
                    dynamicOps.createInt(this.size),
                    dynamicOps.createString("type"),
                    dynamicOps.createString(this.variant.m_86159260())
                )
            )
        );
    }

    public static <T> VillageConfiguration m_20978433(Dynamic<T> dynamic) {
        int i = dynamic.getInt("size_modifier", 0);
        VillagePieces.Variant variant = VillagePieces.Variant.m_15087290(dynamic.getString("type", ""));
        return new VillageConfiguration(i, variant);
    }
}

