package net.minecraft.world.level.biome;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record ClimateSettings(boolean hasPrecipitation, float temperature, Biome.TemperatureModifier temperatureModifier, float downfall) {
    public static final MapCodec<ClimateSettings> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                Codec.BOOL.fieldOf("has_precipitation").forGetter(climateSettings -> climateSettings.hasPrecipitation),
                Codec.FLOAT.fieldOf("temperature").forGetter(climateSettings -> climateSettings.temperature),
                Biome.TemperatureModifier.CODEC
                    .optionalFieldOf("temperature_modifier", Biome.TemperatureModifier.NONE)
                    .forGetter(climateSettings -> climateSettings.temperatureModifier),
                Codec.FLOAT.fieldOf("downfall").forGetter(climateSettings -> climateSettings.downfall)
            )
            .apply(instance, ClimateSettings::new)
    );

    ClimateSettings.Builder asBuilder() {
        return new ClimateSettings.Builder()
            .hasPrecipitation(this.hasPrecipitation)
            .temperature(this.temperature)
            .temperatureAdjustment(this.temperatureModifier)
            .downfall(this.downfall);
    }

    public static class Builder {
        private boolean hasPrecipitation;
        private float temperature;
        private Biome.TemperatureModifier temperatureModifier = Biome.TemperatureModifier.NONE;
        private float downfall;

        public ClimateSettings.Builder hasPrecipitation(boolean bl) {
            this.hasPrecipitation = bl;
            return this;
        }

        public boolean hasPrecipitation() {
            return this.hasPrecipitation;
        }

        public ClimateSettings.Builder temperature(float f) {
            this.temperature = f;
            return this;
        }

        public float temperature() {
            return this.temperature;
        }

        public ClimateSettings.Builder temperatureAdjustment(Biome.TemperatureModifier temperatureModifier) {
            this.temperatureModifier = temperatureModifier;
            return this;
        }

        public Biome.TemperatureModifier temperatureModifier() {
            return this.temperatureModifier;
        }

        public ClimateSettings.Builder downfall(float f) {
            this.downfall = f;
            return this;
        }

        public float downfall() {
            return this.downfall;
        }

        ClimateSettings build() {
            return new ClimateSettings(this.hasPrecipitation, this.temperature, this.temperatureModifier, this.downfall);
        }
    }
}

