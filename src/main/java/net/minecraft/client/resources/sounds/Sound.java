package net.minecraft.client.resources.sounds;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.Weighted;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class Sound implements Weighted<Sound> {
    private final ResourceLocation location;
    private final float volume;
    private final float pitch;
    private final int weight;
    private final Sound.Type type;
    private final boolean stream;
    private final boolean preload;
    private final int attenuationDistance;

    public Sound(String path, float volume, float pitch, int weight, Sound.Type type, boolean stream, boolean preload, int attenuationDistance) {
        this.location = new ResourceLocation(path);
        this.volume = volume;
        this.pitch = pitch;
        this.weight = weight;
        this.type = type;
        this.stream = stream;
        this.preload = preload;
        this.attenuationDistance = attenuationDistance;
    }

    public ResourceLocation getLocation() {
        return this.location;
    }

    public ResourceLocation getPath() {
        return new ResourceLocation(this.location.getNamespace(), "sounds/" + this.location.getPath() + ".ogg");
    }

    public float getVolume() {
        return this.volume;
    }

    public float getPitch() {
        return this.pitch;
    }

    @Override
    public int getWeight() {
        return this.weight;
    }

    public Sound getSound() {
        return this;
    }

    @Override
    public void preloadIfRequired(SoundEngine engine) {
        if (this.preload) {
            engine.requestPreload(this);
        }
    }

    public Sound.Type getType() {
        return this.type;
    }

    public boolean shouldStream() {
        return this.stream;
    }

    public boolean shouldPreload() {
        return this.preload;
    }

    public int getAttenuationDistance() {
        return this.attenuationDistance;
    }

    @Override
    public String toString() {
        return "Sound[" + this.location + "]";
    }

    @Environment(EnvType.CLIENT)
    public enum Type {
        FILE("file"),
        SOUND_EVENT("event");

        private final String name;

        Type(String name) {
            this.name = name;
        }

        @Nullable
        public static Sound.Type getByName(String name) {
            for (Sound.Type type : values()) {
                if (type.name.equals(name)) {
                    return type;
                }
            }

            return null;
        }
    }
}

