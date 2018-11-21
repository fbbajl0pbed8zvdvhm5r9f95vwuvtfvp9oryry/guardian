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

public class RandomRandomSelectorConfiguration implements Configuration {
    public final List<C_3152949<?>> features;
    public final int count;

    public RandomRandomSelectorConfiguration(List<C_3152949<?>> list, int i) {
        this.features = list;
        this.count = i;
    }

    public RandomRandomSelectorConfiguration(Feature<?>[] features, Configuration[] configurations, int i) {
        this(IntStream.range(0, features.length).mapToObj(ix -> m_1146953(features[ix], configurations[ix])).collect(Collectors.toList()), i);
    }

    private static <FC extends Configuration> C_3152949<?> m_1146953(Feature<FC> feature, Configuration configuration) {
        return new C_3152949<>(feature, (FC)configuration);
    }

    @Override
    public <T> Dynamic<T> m_0420110(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("features"),
                    dynamicOps.createList(this.features.stream().map(c_3152949 -> c_3152949.m_4772523(dynamicOps).getValue())),
                    dynamicOps.createString("count"),
                    dynamicOps.createInt(this.count)
                )
            )
        );
    }

    public static <T> RandomRandomSelectorConfiguration m_0079420(Dynamic<T> dynamic) {
        List<C_3152949<?>> list = dynamic.get("features")
            .flatMap(Dynamic::getStream)
            .orElseGet(Stream::empty)
            .map(C_3152949::m_3680612)
            .collect(Collectors.toList());
        int i = dynamic.getInt("count", 0);
        return new RandomRandomSelectorConfiguration(list, i);
    }
}

