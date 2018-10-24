package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import net.minecraft.unmapped.C_27001985;
import net.minecraft.unmapped.C_62232938;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.feature.decorator.DecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;

public class ConfiguredFeature implements Configuration {
    public final C_62232938<?> feature;
    public final C_27001985<?> config;

    public ConfiguredFeature(C_62232938<?> c_62232938, C_27001985<?> c_27001985) {
        this.feature = c_62232938;
        this.config = c_27001985;
    }

    public <F extends Configuration, D extends DecoratorConfiguration> ConfiguredFeature(
        Feature<F> feature, F configuration, FeatureDecorator<D> featureDecorator, D decoratorConfiguration
    ) {
        this(new C_62232938<>(feature, configuration), new C_27001985<>(featureDecorator, decoratorConfiguration));
    }

    @Override
    public String toString() {
        return String.format(
            "< %s [%s | %s] >",
            this.getClass().getSimpleName(),
            Registry.FEATURE.getKey(this.feature.f_72759072),
            Registry.DECORATOR.getKey(this.config.f_64632093)
        );
    }

    public static <T> ConfiguredFeature m_94258540(Dynamic<T> dynamic) {
        C_62232938<?> c_62232938 = C_62232938.m_87897846(dynamic.get("feature").orElseGet(dynamic::emptyMap));
        C_27001985<?> c_27001985 = C_27001985.m_54659115(dynamic.get("decorator").orElseGet(dynamic::emptyMap));
        return new ConfiguredFeature(c_62232938, c_27001985);
    }
}

