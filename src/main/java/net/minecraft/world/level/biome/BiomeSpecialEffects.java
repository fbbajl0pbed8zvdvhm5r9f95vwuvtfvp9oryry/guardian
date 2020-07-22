package net.minecraft.world.level.biome;

import com.mojang.datafixers.util.Function12;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.StringRepresentable;

public class BiomeSpecialEffects {
    public static final Codec<BiomeSpecialEffects> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.INT.fieldOf("fog_color").forGetter((biomeSpecialEffects) -> {
            return biomeSpecialEffects.fogColor;
        }), Codec.INT.fieldOf("water_color").forGetter((biomeSpecialEffects) -> {
            return biomeSpecialEffects.waterColor;
        }), Codec.INT.fieldOf("water_fog_color").forGetter((biomeSpecialEffects) -> {
            return biomeSpecialEffects.waterFogColor;
        }), Codec.INT.fieldOf("sky_color").forGetter((biomeSpecialEffects) -> {
            return biomeSpecialEffects.skyColor;
        }), Codec.INT.optionalFieldOf("foliage_color").forGetter((biomeSpecialEffects) -> {
            return biomeSpecialEffects.foliageColorOverride;
        }), Codec.INT.optionalFieldOf("grass_color").forGetter((biomeSpecialEffects) -> {
            return biomeSpecialEffects.grassColorOverride;
        }), BiomeSpecialEffects.GrassColorModifier.CODEC.optionalFieldOf("grass_color_modifier", BiomeSpecialEffects.GrassColorModifier.NONE).forGetter((biomeSpecialEffects) -> {
            return biomeSpecialEffects.grassColorModifier;
        }), AmbientParticleSettings.CODEC.optionalFieldOf("particle").forGetter((biomeSpecialEffects) -> {
            return biomeSpecialEffects.ambientParticleSettings;
        }), SoundEvent.CODEC.optionalFieldOf("ambient_sound").forGetter((biomeSpecialEffects) -> {
            return biomeSpecialEffects.ambientLoopSoundEvent;
        }), AmbientMoodSettings.CODEC.optionalFieldOf("mood_sound").forGetter((biomeSpecialEffects) -> {
            return biomeSpecialEffects.ambientMoodSettings;
        }), AmbientAdditionsSettings.CODEC.optionalFieldOf("additions_sound").forGetter((biomeSpecialEffects) -> {
            return biomeSpecialEffects.ambientAdditionsSettings;
        }), Music.CODEC.optionalFieldOf("music").forGetter((biomeSpecialEffects) -> {
            return biomeSpecialEffects.backgroundMusic;
        })).apply(instance, (Function12)(BiomeSpecialEffects::new));
    });
    private final int fogColor;
    private final int waterColor;
    private final int waterFogColor;
    private final int skyColor;
    private final Optional<Integer> foliageColorOverride;
    private final Optional<Integer> grassColorOverride;
    private final GrassColorModifier grassColorModifier;
    private final Optional<AmbientParticleSettings> ambientParticleSettings;
    private final Optional<SoundEvent> ambientLoopSoundEvent;
    private final Optional<AmbientMoodSettings> ambientMoodSettings;
    private final Optional<AmbientAdditionsSettings> ambientAdditionsSettings;
    private final Optional<Music> backgroundMusic;

    private BiomeSpecialEffects(int i, int j, int k, int l, Optional<Integer> optional, Optional<Integer> optional2, GrassColorModifier grassColorModifier, Optional<AmbientParticleSettings> optional3, Optional<SoundEvent> optional4, Optional<AmbientMoodSettings> optional5, Optional<AmbientAdditionsSettings> optional6, Optional<Music> optional7) {
        this.fogColor = i;
        this.waterColor = j;
        this.waterFogColor = k;
        this.skyColor = l;
        this.foliageColorOverride = optional;
        this.grassColorOverride = optional2;
        this.grassColorModifier = grassColorModifier;
        this.ambientParticleSettings = optional3;
        this.ambientLoopSoundEvent = optional4;
        this.ambientMoodSettings = optional5;
        this.ambientAdditionsSettings = optional6;
        this.backgroundMusic = optional7;
    }

    @Environment(EnvType.CLIENT)
    public int getFogColor() {
        return this.fogColor;
    }

    @Environment(EnvType.CLIENT)
    public int getWaterColor() {
        return this.waterColor;
    }

    @Environment(EnvType.CLIENT)
    public int getWaterFogColor() {
        return this.waterFogColor;
    }

    @Environment(EnvType.CLIENT)
    public int getSkyColor() {
        return this.skyColor;
    }

    @Environment(EnvType.CLIENT)
    public Optional<Integer> getFoliageColorOverride() {
        return this.foliageColorOverride;
    }

    @Environment(EnvType.CLIENT)
    public Optional<Integer> getGrassColorOverride() {
        return this.grassColorOverride;
    }

    @Environment(EnvType.CLIENT)
    public GrassColorModifier getGrassColorModifier() {
        return this.grassColorModifier;
    }

    @Environment(EnvType.CLIENT)
    public Optional<AmbientParticleSettings> getAmbientParticleSettings() {
        return this.ambientParticleSettings;
    }

    @Environment(EnvType.CLIENT)
    public Optional<SoundEvent> getAmbientLoopSoundEvent() {
        return this.ambientLoopSoundEvent;
    }

    @Environment(EnvType.CLIENT)
    public Optional<AmbientMoodSettings> getAmbientMoodSettings() {
        return this.ambientMoodSettings;
    }

    @Environment(EnvType.CLIENT)
    public Optional<AmbientAdditionsSettings> getAmbientAdditionsSettings() {
        return this.ambientAdditionsSettings;
    }

    @Environment(EnvType.CLIENT)
    public Optional<Music> getBackgroundMusic() {
        return this.backgroundMusic;
    }

    public static enum GrassColorModifier implements StringRepresentable {
        NONE("none") {
            @Environment(EnvType.CLIENT)
            public int modifyColor(double d, double e, int i) {
                return i;
            }
        },
        DARK_FOREST("dark_forest") {
            @Environment(EnvType.CLIENT)
            public int modifyColor(double d, double e, int i) {
                return (i & 16711422) + 2634762 >> 1;
            }
        },
        SWAMP("swamp") {
            @Environment(EnvType.CLIENT)
            public int modifyColor(double d, double e, int i) {
                double f = Biome.BIOME_INFO_NOISE.getValue(d * 0.0225, e * 0.0225, false);
                return f < -0.1 ? 5011004 : 6975545;
            }
        };

        private final String name;
        public static final Codec<GrassColorModifier> CODEC = StringRepresentable.fromEnum(GrassColorModifier::values, GrassColorModifier::byName);
        private static final Map<String, GrassColorModifier> BY_NAME = (Map)Arrays.stream(values()).collect(Collectors.toMap(GrassColorModifier::getName, (grassColorModifier) -> {
            return grassColorModifier;
        }));

        @Environment(EnvType.CLIENT)
        public abstract int modifyColor(double var1, double var3, int var5);

        private GrassColorModifier(String string) {
            this.name = string;
        }

        public String getName() {
            return this.name;
        }

        public String getSerializedName() {
            return this.name;
        }

        public static GrassColorModifier byName(String string) {
            return (GrassColorModifier)BY_NAME.get(string);
        }
    }

    public static class Builder {
        private OptionalInt fogColor = OptionalInt.empty();
        private OptionalInt waterColor = OptionalInt.empty();
        private OptionalInt waterFogColor = OptionalInt.empty();
        private OptionalInt skyColor = OptionalInt.empty();
        private Optional<Integer> foliageColorOverride = Optional.empty();
        private Optional<Integer> grassColorOverride = Optional.empty();
        private GrassColorModifier grassColorModifier;
        private Optional<AmbientParticleSettings> ambientParticle;
        private Optional<SoundEvent> ambientLoopSoundEvent;
        private Optional<AmbientMoodSettings> ambientMoodSettings;
        private Optional<AmbientAdditionsSettings> ambientAdditionsSettings;
        private Optional<Music> backgroundMusic;

        public Builder() {
            this.grassColorModifier = BiomeSpecialEffects.GrassColorModifier.NONE;
            this.ambientParticle = Optional.empty();
            this.ambientLoopSoundEvent = Optional.empty();
            this.ambientMoodSettings = Optional.empty();
            this.ambientAdditionsSettings = Optional.empty();
            this.backgroundMusic = Optional.empty();
        }

        public Builder fogColor(int i) {
            this.fogColor = OptionalInt.of(i);
            return this;
        }

        public Builder waterColor(int i) {
            this.waterColor = OptionalInt.of(i);
            return this;
        }

        public Builder waterFogColor(int i) {
            this.waterFogColor = OptionalInt.of(i);
            return this;
        }

        public Builder skyColor(int i) {
            this.skyColor = OptionalInt.of(i);
            return this;
        }

        public Builder foliageColorOverride(int i) {
            this.foliageColorOverride = Optional.of(i);
            return this;
        }

        public Builder grassColorOverride(int i) {
            this.grassColorOverride = Optional.of(i);
            return this;
        }

        public Builder grassColorModifier(GrassColorModifier grassColorModifier) {
            this.grassColorModifier = grassColorModifier;
            return this;
        }

        public Builder ambientParticle(AmbientParticleSettings ambientParticleSettings) {
            this.ambientParticle = Optional.of(ambientParticleSettings);
            return this;
        }

        public Builder ambientLoopSound(SoundEvent soundEvent) {
            this.ambientLoopSoundEvent = Optional.of(soundEvent);
            return this;
        }

        public Builder ambientMoodSound(AmbientMoodSettings ambientMoodSettings) {
            this.ambientMoodSettings = Optional.of(ambientMoodSettings);
            return this;
        }

        public Builder ambientAdditionsSound(AmbientAdditionsSettings ambientAdditionsSettings) {
            this.ambientAdditionsSettings = Optional.of(ambientAdditionsSettings);
            return this;
        }

        public Builder backgroundMusic(Music music) {
            this.backgroundMusic = Optional.of(music);
            return this;
        }

        public BiomeSpecialEffects build() {
            return new BiomeSpecialEffects(this.fogColor.orElseThrow(() -> {
                return new IllegalStateException("Missing 'fog' color.");
            }), this.waterColor.orElseThrow(() -> {
                return new IllegalStateException("Missing 'water' color.");
            }), this.waterFogColor.orElseThrow(() -> {
                return new IllegalStateException("Missing 'water fog' color.");
            }), this.skyColor.orElseThrow(() -> {
                return new IllegalStateException("Missing 'sky' color.");
            }), this.foliageColorOverride, this.grassColorOverride, this.grassColorModifier, this.ambientParticle, this.ambientLoopSoundEvent, this.ambientMoodSettings, this.ambientAdditionsSettings, this.backgroundMusic);
        }
    }
}

