package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class SoundEngine__DelayedEvent {
    String id;
    float x;
    float y;
    float z;
    float volume;
    float pitch;
    int delay;
    SoundCategory category;

    public SoundEngine__DelayedEvent(String var1, float var2, float var3, float var4, float var5, float var6, int var7, SoundCategory var8) {
        this.id = var1;
        this.x = var2;
        this.y = var3;
        this.z = var4;
        this.volume = var5;
        this.pitch = var6;
        this.delay = var7;
        this.category = var8;
    }
}

