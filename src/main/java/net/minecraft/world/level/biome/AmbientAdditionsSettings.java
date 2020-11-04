package net.minecraft.world.level.biome;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.sounds.SoundEvent;

public class AmbientAdditionsSettings {
    public static final Codec<AmbientAdditionsSettings> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(SoundEvent.CODEC.fieldOf("sound").forGetter((ambientAdditionsSettings) -> {
            return ambientAdditionsSettings.soundEvent;
        }), Codec.DOUBLE.fieldOf("tick_chance").forGetter((ambientAdditionsSettings) -> {
            return ambientAdditionsSettings.tickChance;
        })).apply(instance, (BiFunction)(AmbientAdditionsSettings::new));
    });
    private final SoundEvent soundEvent;
    private final double tickChance;

    public AmbientAdditionsSettings(SoundEvent soundEvent, double d) {
        this.soundEvent = soundEvent;
        this.tickChance = d;
    }

    @Environment(EnvType.CLIENT)
    public SoundEvent getSoundEvent() {
        return this.soundEvent;
    }

    @Environment(EnvType.CLIENT)
    public double getTickChance() {
        return this.tickChance;
    }
}

