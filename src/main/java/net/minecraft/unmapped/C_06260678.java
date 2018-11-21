package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Random;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;

public class C_06260678<FC extends Configuration> {
    public final Feature<FC> f_08522829;
    public final FC f_10945498;
    public final Float f_87016933;

    public C_06260678(Feature<FC> feature, FC configuration, Float float_) {
        this.f_08522829 = feature;
        this.f_10945498 = configuration;
        this.f_87016933 = float_;
    }

    public C_06260678(Feature<FC> feature, Dynamic<?> dynamic, float f) {
        this(feature, feature.m_60356506(dynamic), Float.valueOf(f));
    }

    public <T> Dynamic<T> m_55206998(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("name"),
                    dynamicOps.createString(Registry.FEATURE.getKey(this.f_08522829).toString()),
                    dynamicOps.createString("config"),
                    this.f_10945498.m_80269572(dynamicOps).getValue(),
                    dynamicOps.createString("chance"),
                    dynamicOps.createFloat(this.f_87016933)
                )
            )
        );
    }

    public boolean m_21455127(
        WorldAccess worldAccess, AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator, Random random, BlockPos blockPos
    ) {
        return this.f_08522829.place(worldAccess, abstractChunkGenerator, random, blockPos, this.f_10945498);
    }

    public static <T> C_06260678<?> m_94764473(Dynamic<T> dynamic) {
        Feature<? extends Configuration> feature = (Feature<? extends Configuration>)Registry.FEATURE
            .getOrDefault(new Identifier(dynamic.getString("name", "")));
        return new C_06260678<>(feature, dynamic.get("config").orElseGet(dynamic::emptyMap), dynamic.getFloat("chance", 0.0F));
    }
}

