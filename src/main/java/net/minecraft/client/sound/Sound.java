package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;

@Environment(EnvType.CLIENT)
public class Sound {
    private final Identifier location;
    private final boolean stream;
    private double volume;
    private double pitch;

    public Sound(Identifier var1, double var2, double var4, boolean var6) {
        this.location = var1;
        this.volume = var2;
        this.pitch = var4;
        this.stream = var6;
    }

    public Sound(Sound var1) {
        this.location = var1.location;
        this.volume = var1.volume;
        this.pitch = var1.pitch;
        this.stream = var1.stream;
    }

    public Identifier getLocation() {
        return this.location;
    }

    public double getVolume() {
        return this.volume;
    }

    public void setVolume(double var1) {
        this.volume = var1;
    }

    public double getPitch() {
        return this.pitch;
    }

    public void setPitch(double var1) {
        this.pitch = var1;
    }

    public boolean isStream() {
        return this.stream;
    }
}

