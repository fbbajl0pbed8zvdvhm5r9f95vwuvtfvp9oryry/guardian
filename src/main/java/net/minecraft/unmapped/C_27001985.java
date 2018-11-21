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

public class C_27001985<DC extends DecoratorConfiguration> {
    public final FeatureDecorator<DC> f_64632093;
    public final DC f_45761938;

    public C_27001985(FeatureDecorator<DC> featureDecorator, Dynamic<?> dynamic) {
        this(featureDecorator, featureDecorator.m_60590349(dynamic));
    }

    public C_27001985(FeatureDecorator<DC> featureDecorator, DC decoratorConfiguration) {
        this.f_64632093 = featureDecorator;
        this.f_45761938 = decoratorConfiguration;
    }

    public <FC extends Configuration> boolean m_47283793(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        C_62232938<FC> c_62232938
    ) {
        return this.f_64632093.m_85131041(worldAccess, abstractChunkGenerator, random, blockPos, this.f_45761938, c_62232938);
    }

    public <T> Dynamic<T> m_72448519(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("name"),
                    dynamicOps.createString(Registry.DECORATOR.getKey(this.f_64632093).toString()),
                    dynamicOps.createString("config"),
                    this.f_45761938.m_60452002(dynamicOps).getValue()
                )
            )
        );
    }

    public static <T> C_27001985<?> m_54659115(Dynamic<T> dynamic) {
        FeatureDecorator<? extends DecoratorConfiguration> featureDecorator = (FeatureDecorator<? extends DecoratorConfiguration>)Registry.DECORATOR
            .getOrDefault(new Identifier(dynamic.getString("name", "")));
        return new C_27001985<>(featureDecorator, dynamic.get("config").orElseGet(dynamic::emptyMap));
    }
}

