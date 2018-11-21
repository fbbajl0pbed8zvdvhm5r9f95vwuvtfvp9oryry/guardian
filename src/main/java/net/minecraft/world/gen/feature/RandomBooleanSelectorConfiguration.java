package net.minecraft.world.gen.feature;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.unmapped.C_3152949;
import net.minecraft.world.gen.Configuration;

public class RandomBooleanSelectorConfiguration implements Configuration {
    public final C_3152949<?> featureTrue;
    public final C_3152949<?> featureFalse;

    public RandomBooleanSelectorConfiguration(C_3152949<?> c_3152949, C_3152949<?> c_31529492) {
        this.featureTrue = c_3152949;
        this.featureFalse = c_31529492;
    }

    public RandomBooleanSelectorConfiguration(Feature<?> feature, Configuration configuration, Feature<?> feature2, Configuration configuration2) {
        this(m_5528514(feature, configuration), m_5528514(feature2, configuration2));
    }

    private static <FC extends Configuration> C_3152949<FC> m_5528514(Feature<FC> feature, Configuration configuration) {
        return new C_3152949<>(feature, (FC)configuration);
    }

    @Override
    public <T> Dynamic<T> m_0420110(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("feature_true"),
                    this.featureTrue.m_4772523(dynamicOps).getValue(),
                    dynamicOps.createString("feature_false"),
                    this.featureFalse.m_4772523(dynamicOps).getValue()
                )
            )
        );
    }

    public static <T> RandomBooleanSelectorConfiguration m_5384775(Dynamic<T> dynamic) {
        C_3152949<?> c_3152949 = C_3152949.m_3680612(dynamic.get("feature_true").orElseGet(dynamic::emptyMap));
        C_3152949<?> c_31529492 = C_3152949.m_3680612(dynamic.get("feature_false").orElseGet(dynamic::emptyMap));
        return new RandomBooleanSelectorConfiguration(c_3152949, c_31529492);
    }
}

