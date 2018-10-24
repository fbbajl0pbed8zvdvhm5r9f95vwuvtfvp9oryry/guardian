package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_06260678;
import net.minecraft.unmapped.C_62232938;
import net.minecraft.world.gen.Configuration;

public class RandomSelectorConfiguration implements Configuration {
    public final List<C_06260678<?>> features;
    public final C_62232938<?> defaultFeature;

    public RandomSelectorConfiguration(List<C_06260678<?>> list, C_62232938<?> c_62232938) {
        this.features = list;
        this.defaultFeature = c_62232938;
    }

    public RandomSelectorConfiguration(Feature<?>[] features, Configuration[] configurations, float[] fs, Feature<?> feature, Configuration configuration) {
        this(
            IntStream.range(0, features.length).mapToObj(i -> m_24802246(features[i], configurations[i], fs[i])).collect(Collectors.toList()),
            m_77873750(feature, configuration)
        );
    }

    private static <FC extends Configuration> C_06260678<FC> m_24802246(Feature<FC> feature, Configuration configuration, float f) {
        return new C_06260678<>(feature, (FC)configuration, Float.valueOf(f));
    }

    private static <FC extends Configuration> C_62232938<FC> m_77873750(Feature<FC> feature, Configuration configuration) {
        return new C_62232938<>(feature, (FC)configuration);
    }

    public static <T> RandomSelectorConfiguration m_24821495(Dynamic<T> dynamic) {
        List<C_06260678<?>> list = dynamic.get("features")
            .flatMap(Dynamic::getStream)
            .orElseGet(Stream::empty)
            .map(C_06260678::m_94764473)
            .collect(Collectors.toList());
        C_62232938<?> c_62232938 = C_62232938.m_87897846(dynamic.get("default").orElseGet(dynamic::emptyMap));
        return new RandomSelectorConfiguration(list, c_62232938);
    }
}

