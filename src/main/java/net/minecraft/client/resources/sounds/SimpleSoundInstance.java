package net.minecraft.client.resources.sounds;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

@Environment(EnvType.CLIENT)
public class SimpleSoundInstance extends AbstractSoundInstance {
    public SimpleSoundInstance(SoundEvent soundEvent, SoundSource soundSource, float f, float g, BlockPos blockPos) {
        this(soundEvent, soundSource, f, g, blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5);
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

    public SimpleSoundInstance(SoundEvent soundEvent, SoundSource soundSource, float f, float g, double d, double e, double h) {
        this(soundEvent, soundSource, f, g, false, 0, SoundInstance.Attenuation.LINEAR, d, e, h);
    }

    private SimpleSoundInstance(
        SoundEvent soundEvent,
        SoundSource soundSource,
        float f,
        float g,
        boolean bl,
        int i,
        SoundInstance.Attenuation attenuation,
        double d,
        double e,
        double h
    ) {
        this(soundEvent.getLocation(), soundSource, f, g, bl, i, attenuation, d, e, h, false);
    }

    public SimpleSoundInstance(
        ResourceLocation resourceLocation,
        SoundSource soundSource,
        float f,
        float g,
        boolean bl,
        int i,
        SoundInstance.Attenuation attenuation,
        double d,
        double e,
        double h,
        boolean bl2
    ) {
        super(resourceLocation, soundSource);
        this.volume = f;
        this.pitch = g;
        this.x = d;
        this.y = e;
        this.z = h;
        this.looping = bl;
        this.delay = i;
        this.attenuation = attenuation;
        this.relative = bl2;
    }
}

