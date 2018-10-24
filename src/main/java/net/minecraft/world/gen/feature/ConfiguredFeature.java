package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import net.minecraft.unmapped.C_0523543;
import net.minecraft.unmapped.C_3152949;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.feature.decorator.DecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;

public class ConfiguredFeature implements Configuration {
    public final C_3152949<?> feature;
    public final C_0523543<?> config;

    public ConfiguredFeature(C_3152949<?> c_3152949, C_0523543<?> c_0523543) {
        this.feature = c_3152949;
        this.config = c_0523543;
    }

    public <F extends Configuration, D extends DecoratorConfiguration> ConfiguredFeature(
        Feature<F> feature, F configuration, FeatureDecorator<D> featureDecorator, D decoratorConfiguration
    ) {
        this(new C_3152949<>(feature, configuration), new C_0523543<>(featureDecorator, decoratorConfiguration));
    }

    @Override
    public String toString() {
        return String.format(
            "< %s [%s | %s] >",
            this.getClass().getSimpleName(),
            Registry.f_3193097.getKey(this.feature.f_9334621),
            Registry.f_0365020.getKey(this.config.f_6705333)
        );
    }

    public static <T> ConfiguredFeature m_5345039(Dynamic<T> dynamic) {
        C_3152949<?> c_3152949 = C_3152949.m_3680612(dynamic.get("feature").orElseGet(dynamic::emptyMap));
        C_0523543<?> c_0523543 = C_0523543.m_8618033(dynamic.get("decorator").orElseGet(dynamic::emptyMap));
        return new ConfiguredFeature(c_3152949, c_0523543);
    }
}

