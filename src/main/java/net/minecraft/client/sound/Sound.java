package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class Sound {
    private final Identifier id;
    private final boolean field_8187;
    private double volume;
    private double pitch;

    public Sound(Identifier var1, double var2, double var4, boolean var6) {
        this.id = var1;
        this.volume = var2;
        this.pitch = var4;
        this.field_8187 = var6;
    }

    public Sound(Sound var1) {
        this.id = var1.id;
        this.volume = var1.volume;
        this.pitch = var1.pitch;
        this.field_8187 = var1.field_8187;
    }

    public Identifier getIdentifier() {
        return this.id;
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

    public boolean method_7094() {
        return this.field_8187;
    }
}

