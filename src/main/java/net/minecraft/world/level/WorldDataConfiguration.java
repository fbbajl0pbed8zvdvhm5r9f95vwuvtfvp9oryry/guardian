package net.minecraft.world.level;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;

public record WorldDataConfiguration(DataPackConfig dataPacks, FeatureFlagSet enabledFeatures) {
    public static final String ENABLED_FEATURES_ID = "enabled_features";
    public static final Codec<WorldDataConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(DataPackConfig.CODEC.optionalFieldOf("DataPacks", DataPackConfig.DEFAULT).forGetter(WorldDataConfiguration::dataPacks), FeatureFlags.CODEC.optionalFieldOf("enabled_features", FeatureFlags.DEFAULT_FLAGS).forGetter(WorldDataConfiguration::enabledFeatures)).apply(instance, (BiFunction)(WorldDataConfiguration::new));
    });
    public static final WorldDataConfiguration DEFAULT;

    public WorldDataConfiguration(DataPackConfig dataPackConfig, FeatureFlagSet featureFlagSet) {
        this.dataPacks = dataPackConfig;
        this.enabledFeatures = featureFlagSet;
    }

    public WorldDataConfiguration expandFeatures(FeatureFlagSet featureFlagSet) {
        return new WorldDataConfiguration(this.dataPacks, this.enabledFeatures.join(featureFlagSet));
    }

    public DataPackConfig dataPacks() {
        return this.dataPacks;
    }

    public FeatureFlagSet enabledFeatures() {
        return this.enabledFeatures;
    }

    static {
        DEFAULT = new WorldDataConfiguration(DataPackConfig.DEFAULT, FeatureFlags.DEFAULT_FLAGS);
    }
}

