package net.minecraft.world.gen.feature;

import net.minecraft.world.gen.Configuration;

public class RandomBooleanSelectorConfiguration implements Configuration {
    public final Feature<?> featureTrue;
    public final Configuration configTrue;
    public final Feature<?> featureFalse;
    public final Configuration configFalse;

    public <FC extends Configuration> RandomBooleanSelectorConfiguration(
        Feature<?> feature, Configuration configuration, Feature<?> feature2, Configuration configuration2
    ) {
        this.featureTrue = feature;
        this.configTrue = configuration;
        this.featureFalse = feature2;
        this.configFalse = configuration2;
    }
}

