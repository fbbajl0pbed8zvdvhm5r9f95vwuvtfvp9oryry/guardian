package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_62232938;
import net.minecraft.world.gen.Configuration;

public class SimpleRandomSelectorConfiguration implements Configuration {
    public final List<C_62232938<?>> features;

    public SimpleRandomSelectorConfiguration(List<C_62232938<?>> list) {
        this.features = list;
    }

    public SimpleRandomSelectorConfiguration(Feature<?>[] features, Configuration[] configurations) {
        this(IntStream.range(0, features.length).mapToObj(i -> m_97151680(features[i], configurations[i])).collect(Collectors.toList()));
    }

    private static <FC extends Configuration> C_62232938<FC> m_97151680(Feature<FC> feature, Configuration configuration) {
        return new C_62232938<>(feature, (FC)configuration);
    }

    public static <T> SimpleRandomSelectorConfiguration m_53912737(Dynamic<T> dynamic) {
        List<C_62232938<?>> list = dynamic.get("features")
            .flatMap(Dynamic::getStream)
            .orElseGet(Stream::empty)
            .map(C_62232938::m_87897846)
            .collect(Collectors.toList());
        return new SimpleRandomSelectorConfiguration(list);
    }
}

