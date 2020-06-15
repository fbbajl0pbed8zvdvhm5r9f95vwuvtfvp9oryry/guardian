package net.minecraft.client.resources.sounds;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

@Environment(EnvType.CLIENT)
public abstract class AbstractSoundInstance implements SoundInstance {
    protected Sound sound;
    protected final SoundSource source;
    protected final ResourceLocation location;
    protected float volume;
    protected float pitch;
    protected double x;
    protected double y;
    protected double z;
    protected boolean looping;
    protected int delay;
    protected SoundInstance.Attenuation attenuation;
    protected boolean priority;
    protected boolean relative;

    protected AbstractSoundInstance(SoundEvent soundEvent, SoundSource soundSource) {
        this(soundEvent.getLocation(), soundSource);
    }

    protected AbstractSoundInstance(ResourceLocation resourceLocation, SoundSource soundSource) {
        this.volume = 1.0F;
        this.pitch = 1.0F;
        this.attenuation = SoundInstance.Attenuation.LINEAR;
        this.location = resourceLocation;
        this.source = soundSource;
    }

    public ResourceLocation getLocation() {
        return this.location;
    }

    public WeighedSoundEvents resolve(SoundManager soundManager) {
        WeighedSoundEvents weighedSoundEvents = soundManager.getSoundEvent(this.location);
        if (weighedSoundEvents == null) {
            this.sound = SoundManager.EMPTY_SOUND;
        } else {
            this.sound = weighedSoundEvents.getSound();
        }

        return weighedSoundEvents;
    }

    public Sound getSound() {
        return this.sound;
    }

    public SoundSource getSource() {
        return this.source;
    }

    public boolean isLooping() {
        return this.looping;
    }

    public int getDelay() {
        return this.delay;
    }

    public float getVolume() {
        return this.volume * this.sound.getVolume();
    }

    public float getPitch() {
        return this.pitch * this.sound.getPitch();
    }

    public double getX() {
        return this.x;
    }

    public double getY() {
        return this.y;
    }

    public double getZ() {
        return this.z;
    }

    public SoundInstance.Attenuation getAttenuation() {
        return this.attenuation;
    }

    public boolean isRelative() {
        return this.relative;
    }

    public String toString() {
        return "SoundInstance[" + this.location + "]";
    }
}

