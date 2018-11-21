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

public class C_62232938<FC extends Configuration> {
    public final Feature<FC> f_72759072;
    public final FC f_27609132;

    public C_62232938(Feature<FC> feature, FC configuration) {
        this.f_72759072 = feature;
        this.f_27609132 = configuration;
    }

    public C_62232938(Feature<FC> feature, Dynamic<?> dynamic) {
        this(feature, feature.m_60356506(dynamic));
    }

    public <T> Dynamic<T> m_45611155(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("name"),
                    dynamicOps.createString(Registry.FEATURE.getKey(this.f_72759072).toString()),
                    dynamicOps.createString("config"),
                    this.f_27609132.m_80269572(dynamicOps).getValue()
                )
            )
        );
    }

    public boolean m_81244591(
        WorldAccess worldAccess, AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator, Random random, BlockPos blockPos
    ) {
        return this.f_72759072.place(worldAccess, abstractChunkGenerator, random, blockPos, this.f_27609132);
    }

    public static <T> C_62232938<?> m_87897846(Dynamic<T> dynamic) {
        Feature<? extends Configuration> feature = (Feature<? extends Configuration>)Registry.FEATURE
            .getOrDefault(new Identifier(dynamic.getString("name", "")));
        return new C_62232938<>(feature, dynamic.get("config").orElseGet(dynamic::emptyMap));
    }
}

