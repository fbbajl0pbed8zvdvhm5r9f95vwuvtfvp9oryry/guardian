package net.minecraft.world.level.biome;

import java.util.Objects;
import javax.annotation.Nullable;

public class BiomeBuilder {
    @Nullable
    private ClimateSettings.Builder climateSettings;
    @Nullable
    private BiomeSpecialEffects.Builder specialEffects;
    @Nullable
    private MobSpawnSettings.Builder mobSpawnSettings;
    @Nullable
    private BiomeGenerationSettings.PlainBuilder generationSettings;

    public BiomeBuilder climate(ClimateSettings.Builder builder) {
        this.climateSettings = builder;
        return this;
    }

    public ClimateSettings.Builder climateSettings() {
        return Objects.requireNonNull(this.climateSettings);
    }

    public BiomeBuilder specialEffects(BiomeSpecialEffects.Builder builder) {
        this.specialEffects = builder;
        return this;
    }

    public BiomeSpecialEffects.Builder specialEffects() {
        return Objects.requireNonNull(this.specialEffects);
    }

    public BiomeBuilder mobSpawnSettings(MobSpawnSettings.Builder builder) {
        this.mobSpawnSettings = builder;
        return this;
    }

    public MobSpawnSettings.Builder mobSpawnSettings() {
        return Objects.requireNonNull(this.mobSpawnSettings);
    }

    public BiomeBuilder generationSettings(BiomeGenerationSettings.PlainBuilder plainBuilder) {
        this.generationSettings = plainBuilder;
        return this;
    }

    public BiomeGenerationSettings.PlainBuilder generationSettings() {
        return Objects.requireNonNull(this.generationSettings);
    }

    public Biome build() {
        if (this.climateSettings != null && this.specialEffects != null && this.mobSpawnSettings != null && this.generationSettings != null) {
            return new Biome(this.climateSettings.build(), this.specialEffects.build(), this.generationSettings.build(), this.mobSpawnSettings.build());
        } else {
            throw new IllegalStateException("You are missing parameters to build a proper biome\n" + this);
        }
    }

    @Override
    public String toString() {
        return "BiomeBuilder{\nclimateSettings="
            + this.climateSettings
            + ",\nspecialEffects="
            + this.specialEffects
            + ",\nmobSpawnSettings="
            + this.mobSpawnSettings
            + ",\ngenerationSettings="
            + this.generationSettings
            + ",\n}";
    }
}

