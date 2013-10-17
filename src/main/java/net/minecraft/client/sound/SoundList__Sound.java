package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SoundList__Sound {
    private String name;
    private float volume = 1.0F;
    private float pitch = 1.0F;
    private int weight = 1;
    private SoundList__Sound__Type type = SoundList__Sound__Type.FILE;
    private boolean stream = false;

    public String getName() {
        return this.name;
    }

    public void setName(String var1) {
        this.name = var1;
    }

    public float getVolume() {
        return this.volume;
    }

    public void setVolume(float var1) {
        this.volume = var1;
    }

    public float getPitch() {
        return this.pitch;
    }

    public void setPitch(float var1) {
        this.pitch = var1;
    }

    public int getWeight() {
        return this.weight;
    }

    public void setWeight(int var1) {
        this.weight = var1;
    }

    public SoundList__Sound__Type getType() {
        return this.type;
    }

    public void setType(SoundList__Sound__Type var1) {
        this.type = var1;
    }

    public boolean isStream() {
        return this.stream;
    }

    public void setStream(boolean var1) {
        this.stream = var1;
    }
}

