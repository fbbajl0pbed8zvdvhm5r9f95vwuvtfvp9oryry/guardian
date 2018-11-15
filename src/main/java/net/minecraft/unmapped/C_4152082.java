package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;

public class C_4152082<FC extends Configuration> {
    public final Feature<FC> f_9051270;
    public final FC f_1530500;
    public final Float f_6252719;

    public C_4152082(Feature<FC> feature, FC configuration, Float float_) {
        this.f_9051270 = feature;
        this.f_1530500 = configuration;
        this.f_6252719 = float_;
    }

    public C_4152082(Feature<FC> feature, Dynamic<?> dynamic, float f) {
        this(feature, feature.m_5230417(dynamic), Float.valueOf(f));
    }

    public boolean m_6123812(
        WorldAccess worldAccess, AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator, Random random, BlockPos blockPos
    ) {
        return this.f_9051270.place(worldAccess, abstractChunkGenerator, random, blockPos, this.f_1530500);
    }

    public static <T> C_4152082<?> m_0448994(Dynamic<T> dynamic) {
        Feature<? extends Configuration> feature = (Feature<? extends Configuration>)Registry.f_3193097
            .getOrDefault(new Identifier(dynamic.getString("name", "")));
        return new C_4152082<>(feature, dynamic.get("config").orElseGet(dynamic::emptyMap), dynamic.getFloat("chance", 0.0F));
    }
}

