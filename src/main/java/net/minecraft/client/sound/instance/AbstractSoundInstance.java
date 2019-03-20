package net.minecraft.client.sound.instance;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.Sound;
import net.minecraft.client.sound.SoundPool;
import net.minecraft.client.sound.system.SoundManager;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;

@Environment(EnvType.CLIENT)
public abstract class AbstractSoundInstance implements SoundInstance {
    protected Sound sound;
    @Nullable
    private SoundPool pool;
    protected final SoundCategory category;
    protected final Identifier location;
    protected float pitch = 1.0F;
    protected float volume = 1.0F;
    protected float x;
    protected float y;
    protected float z;
    protected boolean looping;
    protected int period;
    protected SoundInstance.Attenuation attenuation = SoundInstance.Attenuation.LINEAR;
    protected boolean f_81250317;
    protected boolean f_22606805;

    protected AbstractSoundInstance(SoundEvent soundEvent, SoundCategory soundCategory) {
        this(soundEvent.getLocation(), soundCategory);
    }

    protected AbstractSoundInstance(Identifier identifier, SoundCategory soundCategory) {
        this.location = identifier;
        this.category = soundCategory;
    }

    @Override
    public Identifier getLocation() {
        return this.location;
    }

    @Override
    public SoundPool resolve(SoundManager soundManager) {
        this.pool = soundManager.get(this.location);
        if (this.pool == null) {
            this.sound = SoundManager.MISSING_SOUND;
        } else {
            this.sound = this.pool.get();
        }

        return this.pool;
    }

    @Override
    public Sound getSound() {
        return this.sound;
    }

    @Override
    public SoundCategory getCategory() {
        return this.category;
    }

    @Override
    public boolean isLooping() {
        return this.looping;
    }

    @Override
    public int getPeriod() {
        return this.period;
    }

    @Override
    public float getVolume() {
        return this.pitch * this.sound.getVolume();
    }

    @Override
    public float getPitch() {
        return this.volume * this.sound.getPitch();
    }

    @Override
    public float getX() {
        return this.x;
    }

    @Override
    public float getY() {
        return this.y;
    }

    @Override
    public float getZ() {
        return this.z;
    }

    @Override
    public SoundInstance.Attenuation getAttenuationType() {
        return this.attenuation;
    }

    @Override
    public boolean isRelative() {
        return this.f_22606805;
    }
}

