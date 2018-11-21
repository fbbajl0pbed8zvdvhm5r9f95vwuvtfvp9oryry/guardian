package net.minecraft.world.gen.feature;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_3152949;
import net.minecraft.world.gen.Configuration;

public class SimpleRandomSelectorConfiguration implements Configuration {
    public final List<C_3152949<?>> features;

    public SimpleRandomSelectorConfiguration(List<C_3152949<?>> list) {
        this.features = list;
    }

    public SimpleRandomSelectorConfiguration(Feature<?>[] features, Configuration[] configurations) {
        this(IntStream.range(0, features.length).mapToObj(i -> m_7214148(features[i], configurations[i])).collect(Collectors.toList()));
    }

    private static <FC extends Configuration> C_3152949<FC> m_7214148(Feature<FC> feature, Configuration configuration) {
        return new C_3152949<>(feature, (FC)configuration);
    }

    @Override
    public <T> Dynamic<T> m_0420110(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("features"),
                    dynamicOps.createList(this.features.stream().map(c_3152949 -> c_3152949.m_4772523(dynamicOps).getValue()))
                )
            )
        );
    }

    public static <T> SimpleRandomSelectorConfiguration m_3512420(Dynamic<T> dynamic) {
        List<C_3152949<?>> list = dynamic.get("features")
            .flatMap(Dynamic::getStream)
            .orElseGet(Stream::empty)
            .map(C_3152949::m_3680612)
            .collect(Collectors.toList());
        return new SimpleRandomSelectorConfiguration(list);
    }
}

