package net.minecraft.world.gen.feature;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_3152949;
import net.minecraft.unmapped.C_4152082;
import net.minecraft.world.gen.Configuration;

public class RandomSelectorConfiguration implements Configuration {
    public final List<C_4152082<?>> features;
    public final C_3152949<?> defaultFeature;

    public RandomSelectorConfiguration(List<C_4152082<?>> list, C_3152949<?> c_3152949) {
        this.features = list;
        this.defaultFeature = c_3152949;
    }

    public RandomSelectorConfiguration(Feature<?>[] features, Configuration[] configurations, float[] fs, Feature<?> feature, Configuration configuration) {
        this(
            IntStream.range(0, features.length).mapToObj(i -> m_0463476(features[i], configurations[i], fs[i])).collect(Collectors.toList()),
            m_0782453(feature, configuration)
        );
    }

    private static <FC extends Configuration> C_4152082<FC> m_0463476(Feature<FC> feature, Configuration configuration, float f) {
        return new C_4152082<>(feature, (FC)configuration, Float.valueOf(f));
    }

    private static <FC extends Configuration> C_3152949<FC> m_0782453(Feature<FC> feature, Configuration configuration) {
        return new C_3152949<>(feature, (FC)configuration);
    }

    @Override
    public <T> Dynamic<T> m_0420110(DynamicOps<T> dynamicOps) {
        T object = dynamicOps.createList(this.features.stream().map(c_4152082 -> c_4152082.m_2425951(dynamicOps).getValue()));
        T object2 = this.defaultFeature.m_4772523(dynamicOps).getValue();
        return new Dynamic<>(
            dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("features"), object, dynamicOps.createString("default"), object2))
        );
    }

    public static <T> RandomSelectorConfiguration m_8327655(Dynamic<T> dynamic) {
        List<C_4152082<?>> list = dynamic.get("features")
            .flatMap(Dynamic::getStream)
            .orElseGet(Stream::empty)
            .map(C_4152082::m_0448994)
            .collect(Collectors.toList());
        C_3152949<?> c_3152949 = C_3152949.m_3680612(dynamic.get("default").orElseGet(dynamic::emptyMap));
        return new RandomSelectorConfiguration(list, c_3152949);
    }
}

