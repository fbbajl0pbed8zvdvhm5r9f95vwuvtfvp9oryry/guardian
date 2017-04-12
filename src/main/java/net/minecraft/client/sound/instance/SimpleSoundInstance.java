package net.minecraft.client.sound.instance;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
public class SimpleSoundInstance extends AbstractSoundInstance {
    public SimpleSoundInstance(SoundEvent soundEvent, SoundCategory soundCategory, float f, float g, BlockPos blockPos) {
        this(soundEvent, soundCategory, f, g, blockPos.getX() + 0.5F, blockPos.getY() + 0.5F, blockPos.getZ() + 0.5F);
    }

    public static SimpleSoundInstance of(SoundEvent soundEvent, float f) {
        return new SimpleSoundInstance(soundEvent, SoundCategory.MASTER, 0.25F, f, false, 0, SoundInstance.Attenuation.NONE, 0.0F, 0.0F, 0.0F);
    }

    public static SimpleSoundInstance of(SoundEvent soundEvent) {
        return new SimpleSoundInstance(soundEvent, SoundCategory.MUSIC, 1.0F, 1.0F, false, 0, SoundInstance.Attenuation.NONE, 0.0F, 0.0F, 0.0F);
    }

    public static SimpleSoundInstance of(SoundEvent soundEvent, float f, float g, float h) {
        return new SimpleSoundInstance(soundEvent, SoundCategory.RECORDS, 4.0F, 1.0F, false, 0, SoundInstance.Attenuation.LINEAR, f, g, h);
    }

    public SimpleSoundInstance(SoundEvent soundEvent, SoundCategory soundCategory, float f, float g, float h, float i, float j) {
        this(soundEvent, soundCategory, f, g, false, 0, SoundInstance.Attenuation.LINEAR, h, i, j);
    }

    public SimpleSoundInstance(
        Identifier identifier,
        SoundCategory soundCategory,
        float f,
        float g,
        boolean bl,
        int i,
        SoundInstance.Attenuation attenuation,
        float h,
        float j,
        float k
    ) {
        this(SoundEvent.REGISTRY.get(identifier), soundCategory, f, g, bl, i, attenuation, h, j, k);
    }

    public SimpleSoundInstance(
        SoundEvent soundEvent,
        SoundCategory soundCategory,
        float f,
        float g,
        boolean bl,
        int i,
        SoundInstance.Attenuation attenuation,
        float h,
        float j,
        float k
    ) {
        super(soundEvent, soundCategory);
        this.volume = f;
        this.pitch = g;
        this.x = h;
        this.y = j;
        this.z = k;
        this.looping = bl;
        this.period = i;
        this.attenuation = attenuation;
    }
}

