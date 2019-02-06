package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.system.SoundEngine;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class Sound implements SoundContainer<Sound> {
    private final Identifier location;
    private final float volume;
    private final float pitch;
    private final int weight;
    private final Sound.Type type;
    private final boolean stream;
    private final boolean preload;
    private final int attenuationDistance;

    public Sound(String string, float f, float g, int i, Sound.Type type, boolean bl, boolean bl2, int j) {
        this.location = new Identifier(string);
        this.volume = f;
        this.pitch = g;
        this.weight = i;
        this.type = type;
        this.stream = bl;
        this.preload = bl2;
        this.attenuationDistance = j;
    }

    public Identifier getLocation() {
        return this.location;
    }

    public Identifier getPath() {
        return new Identifier(this.location.getNamespace(), "sounds/" + this.location.getPath() + ".ogg");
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

    public Sound get() {
        return this;
    }

    @Override
    public void m_01898177(SoundEngine soundEngine) {
        if (this.preload) {
            soundEngine.preloadSound(this);
        }
    }

    public Sound.Type getType() {
        return this.type;
    }

    public boolean isStream() {
        return this.stream;
    }

    public boolean isPreload() {
        return this.preload;
    }

    public int getAttenuationDistance() {
        return this.attenuationDistance;
    }

    @Environment(EnvType.CLIENT)
    public enum Type {
        FILE("file"),
        SOUND_EVENT("event");

        private final String id;

        Type(String string) {
            this.id = string;
        }

        public static Sound.Type byId(String string) {
            for (Sound.Type type : values()) {
                if (type.id.equals(string)) {
                    return type;
                }
            }

            return null;
        }
    }
}

