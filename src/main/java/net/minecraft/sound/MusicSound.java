package net.minecraft.sound;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.registry.entry.RegistryEntry;

public record MusicSound(RegistryEntry<SoundEvent> sound, int minDelay, int maxDelay, boolean replaceCurrentMusic) {
    public static final Codec<MusicSound> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                SoundEvent.ENTRY_CODEC.fieldOf("sound").forGetter(sound -> sound.sound),
                Codec.INT.fieldOf("min_delay").forGetter(sound -> sound.minDelay),
                Codec.INT.fieldOf("max_delay").forGetter(sound -> sound.maxDelay),
                Codec.BOOL.fieldOf("replace_current_music").forGetter(sound -> sound.replaceCurrentMusic)
            )
            .apply(instance, MusicSound::new)
    );
}

