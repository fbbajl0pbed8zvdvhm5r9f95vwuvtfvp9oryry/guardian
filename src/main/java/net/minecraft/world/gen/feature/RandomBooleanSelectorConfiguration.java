package net.minecraft.world.gen.feature;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.unmapped.C_62232938;
import net.minecraft.world.gen.Configuration;

public class RandomBooleanSelectorConfiguration implements Configuration {
    public final C_62232938<?> featureTrue;
    public final C_62232938<?> featureFalse;

    public RandomBooleanSelectorConfiguration(C_62232938<?> c_62232938, C_62232938<?> c_622329382) {
        this.featureTrue = c_62232938;
        this.featureFalse = c_622329382;
    }

    public RandomBooleanSelectorConfiguration(Feature<?> feature, Configuration configuration, Feature<?> feature2, Configuration configuration2) {
        this(m_25655147(feature, configuration), m_25655147(feature2, configuration2));
    }

    private static <FC extends Configuration> C_62232938<FC> m_25655147(Feature<FC> feature, Configuration configuration) {
        return new C_62232938<>(feature, (FC)configuration);
    }

    @Override
    public <T> Dynamic<T> m_80269572(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("feature_true"),
                    this.featureTrue.m_45611155(dynamicOps).getValue(),
                    dynamicOps.createString("feature_false"),
                    this.featureFalse.m_45611155(dynamicOps).getValue()
                )
            )
        );
    }

    public static <T> RandomBooleanSelectorConfiguration m_61081964(Dynamic<T> dynamic) {
        C_62232938<?> c_62232938 = C_62232938.m_87897846(dynamic.get("feature_true").orElseGet(dynamic::emptyMap));
        C_62232938<?> c_622329382 = C_62232938.m_87897846(dynamic.get("feature_false").orElseGet(dynamic::emptyMap));
        return new RandomBooleanSelectorConfiguration(c_62232938, c_622329382);
    }
}

