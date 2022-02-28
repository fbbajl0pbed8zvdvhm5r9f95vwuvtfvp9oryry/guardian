package net.minecraft.world.level.biome;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.sounds.SoundEvent;

public class AmbientAdditionsSettings {
    public static final Codec<AmbientAdditionsSettings> CODEC = RecordCodecBuilder.create(
        codec -> codec.group(
                SoundEvent.CODEC.fieldOf("sound").forGetter(settings -> settings.soundEvent),
                Codec.DOUBLE.fieldOf("tick_chance").forGetter(settings -> settings.tickChance)
            )
            .apply(codec, AmbientAdditionsSettings::new)
    );
    private final SoundEvent soundEvent;
    private final double tickChance;

    public AmbientAdditionsSettings(SoundEvent soundEvent, double tickChance) {
        this.soundEvent = soundEvent;
        this.tickChance = tickChance;
    }

    public SoundEvent getSoundEvent() {
        return this.soundEvent;
    }

    public double getTickChance() {
        return this.tickChance;
    }
}

