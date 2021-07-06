package net.minecraft.client.resources.sounds;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

@Environment(EnvType.CLIENT)
public class SimpleSoundInstance extends AbstractSoundInstance {
    public SimpleSoundInstance(SoundEvent soundEvent, SoundSource source, float volume, float pitch, BlockPos pos) {
        this(soundEvent, source, volume, pitch, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
    }

    public static SimpleSoundInstance forUI(SoundEvent sound, float pitch) {
        return forUI(sound, pitch, 0.25F);
    }

    public static SimpleSoundInstance forUI(SoundEvent sound, float pitch, float volume) {
        return new SimpleSoundInstance(sound.getLocation(), SoundSource.MASTER, volume, pitch, false, 0, SoundInstance.Attenuation.NONE, 0.0, 0.0, 0.0, true);
    }

    public static SimpleSoundInstance forMusic(SoundEvent sound) {
        return new SimpleSoundInstance(sound.getLocation(), SoundSource.MUSIC, 1.0F, 1.0F, false, 0, SoundInstance.Attenuation.NONE, 0.0, 0.0, 0.0, true);
    }

    public static SimpleSoundInstance forRecord(SoundEvent sound, double x, double y, double z) {
        return new SimpleSoundInstance(sound, SoundSource.RECORDS, 4.0F, 1.0F, false, 0, SoundInstance.Attenuation.LINEAR, x, y, z);
    }

    public static SimpleSoundInstance forLocalAmbience(SoundEvent sound, float volume, float pitch) {
        return new SimpleSoundInstance(sound.getLocation(), SoundSource.AMBIENT, pitch, volume, false, 0, SoundInstance.Attenuation.NONE, 0.0, 0.0, 0.0, true);
    }

    public static SimpleSoundInstance forAmbientAddition(SoundEvent sound) {
        return forLocalAmbience(sound, 1.0F, 1.0F);
    }

    public static SimpleSoundInstance forAmbientMood(SoundEvent sound, double x, double y, double z) {
        return new SimpleSoundInstance(sound, SoundSource.AMBIENT, 1.0F, 1.0F, false, 0, SoundInstance.Attenuation.LINEAR, x, y, z);
    }

    public SimpleSoundInstance(SoundEvent soundEvent, SoundSource source, float volume, float pitch, double x, double y, double z) {
        this(soundEvent, source, volume, pitch, false, 0, SoundInstance.Attenuation.LINEAR, x, y, z);
    }

    private SimpleSoundInstance(
        SoundEvent soundEvent,
        SoundSource source,
        float volume,
        float pitch,
        boolean looping,
        int delay,
        SoundInstance.Attenuation attenuation,
        double x,
        double y,
        double z
    ) {
        this(soundEvent.getLocation(), source, volume, pitch, looping, delay, attenuation, x, y, z, false);
    }

    public SimpleSoundInstance(
        ResourceLocation location,
        SoundSource source,
        float volume,
        float pitch,
        boolean looping,
        int delay,
        SoundInstance.Attenuation attenuation,
        double x,
        double y,
        double z,
        boolean relative
    ) {
        super(location, source);
        this.volume = volume;
        this.pitch = pitch;
        this.x = x;
        this.y = y;
        this.z = z;
        this.looping = looping;
        this.delay = delay;
        this.attenuation = attenuation;
        this.relative = relative;
    }
}

