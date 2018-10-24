package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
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

    public static <T> SimpleRandomSelectorConfiguration m_3512420(Dynamic<T> dynamic) {
        List<C_3152949<?>> list = dynamic.get("features")
            .flatMap(Dynamic::getStream)
            .orElseGet(Stream::empty)
            .map(C_3152949::m_3680612)
            .collect(Collectors.toList());
        return new SimpleRandomSelectorConfiguration(list);
    }
}

