package net.minecraft.world.gen.feature;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_62232938;
import net.minecraft.world.gen.Configuration;

public class RandomRandomSelectorConfiguration implements Configuration {
    public final List<C_62232938<?>> features;
    public final int count;

    public RandomRandomSelectorConfiguration(List<C_62232938<?>> list, int i) {
        this.features = list;
        this.count = i;
    }

    public RandomRandomSelectorConfiguration(Feature<?>[] features, Configuration[] configurations, int i) {
        this(IntStream.range(0, features.length).mapToObj(ix -> m_81951541(features[ix], configurations[ix])).collect(Collectors.toList()), i);
    }

    private static <FC extends Configuration> C_62232938<?> m_81951541(Feature<FC> feature, Configuration configuration) {
        return new C_62232938<>(feature, (FC)configuration);
    }

    @Override
    public <T> Dynamic<T> m_80269572(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("features"),
                    dynamicOps.createList(this.features.stream().map(c_62232938 -> c_62232938.m_45611155(dynamicOps).getValue())),
                    dynamicOps.createString("count"),
                    dynamicOps.createInt(this.count)
                )
            )
        );
    }

    public static <T> RandomRandomSelectorConfiguration m_45175019(Dynamic<T> dynamic) {
        List<C_62232938<?>> list = dynamic.get("features")
            .flatMap(Dynamic::getStream)
            .orElseGet(Stream::empty)
            .map(C_62232938::m_87897846)
            .collect(Collectors.toList());
        int i = dynamic.getInt("count", 0);
        return new RandomRandomSelectorConfiguration(list, i);
    }
}

