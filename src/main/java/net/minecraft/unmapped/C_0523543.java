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
import net.minecraft.world.gen.feature.decorator.DecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;

public class C_0523543<DC extends DecoratorConfiguration> {
    public final FeatureDecorator<DC> f_6705333;
    public final DC f_0898855;

    public C_0523543(FeatureDecorator<DC> featureDecorator, Dynamic<?> dynamic) {
        this(featureDecorator, featureDecorator.m_4166604(dynamic));
    }

    public C_0523543(FeatureDecorator<DC> featureDecorator, DC decoratorConfiguration) {
        this.f_6705333 = featureDecorator;
        this.f_0898855 = decoratorConfiguration;
    }

    public <FC extends Configuration> boolean m_8887916(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        C_3152949<FC> c_3152949
    ) {
        return this.f_6705333.m_7484339(worldAccess, abstractChunkGenerator, random, blockPos, this.f_0898855, c_3152949);
    }

    public <T> Dynamic<T> m_8948127(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("name"),
                    dynamicOps.createString(Registry.f_0365020.getKey(this.f_6705333).toString()),
                    dynamicOps.createString("config"),
                    this.f_0898855.m_2732983(dynamicOps).getValue()
                )
            )
        );
    }

    public static <T> C_0523543<?> m_8618033(Dynamic<T> dynamic) {
        FeatureDecorator<? extends DecoratorConfiguration> featureDecorator = (FeatureDecorator<? extends DecoratorConfiguration>)Registry.f_0365020
            .getOrDefault(new Identifier(dynamic.getString("name", "")));
        return new C_0523543<>(featureDecorator, dynamic.get("config").orElseGet(dynamic::emptyMap));
    }
}

