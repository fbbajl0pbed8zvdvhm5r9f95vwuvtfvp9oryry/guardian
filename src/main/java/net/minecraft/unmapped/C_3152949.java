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

public class C_3152949<FC extends Configuration> {
    public final Feature<FC> f_9334621;
    public final FC f_2408151;

    public C_3152949(Feature<FC> feature, FC configuration) {
        this.f_9334621 = feature;
        this.f_2408151 = configuration;
    }

    public C_3152949(Feature<FC> feature, Dynamic<?> dynamic) {
        this(feature, feature.m_5230417(dynamic));
    }

    public <T> Dynamic<T> m_4772523(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("name"),
                    dynamicOps.createString(Registry.f_3193097.getKey(this.f_9334621).toString()),
                    dynamicOps.createString("config"),
                    this.f_2408151.m_0420110(dynamicOps).getValue()
                )
            )
        );
    }

    public boolean m_4136252(
        WorldAccess worldAccess, AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator, Random random, BlockPos blockPos
    ) {
        return this.f_9334621.place(worldAccess, abstractChunkGenerator, random, blockPos, this.f_2408151);
    }

    public static <T> C_3152949<?> m_3680612(Dynamic<T> dynamic) {
        Feature<? extends Configuration> feature = (Feature<? extends Configuration>)Registry.f_3193097
            .getOrDefault(new Identifier(dynamic.getString("name", "")));
        return new C_3152949<>(feature, dynamic.get("config").orElseGet(dynamic::emptyMap));
    }
}

