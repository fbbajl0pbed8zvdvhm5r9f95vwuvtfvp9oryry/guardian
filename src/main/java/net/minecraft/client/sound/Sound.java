package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class Sound {
    private final Identifier location;
    private final boolean stream;
    private double volume;
    private double pitch;

    public Sound(Identifier identifier, double d, double e, boolean bl) {
        this.location = identifier;
        this.volume = d;
        this.pitch = e;
        this.stream = bl;
    }

    public Sound(Sound sound) {
        this.location = sound.location;
        this.volume = sound.volume;
        this.pitch = sound.pitch;
        this.stream = sound.stream;
    }

    public Identifier getLocation() {
        return this.location;
    }

    public double getVolume() {
        return this.volume;
    }

    public void setVolume(double d) {
        this.volume = d;
    }

    public double getPitch() {
        return this.pitch;
    }

    public void setPitch(double d) {
        this.pitch = d;
    }

    public boolean isStream() {
        return this.stream;
    }
}

