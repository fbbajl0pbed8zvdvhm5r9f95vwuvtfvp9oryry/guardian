package net.minecraft.client.sound.system;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.Sound;
import net.minecraft.client.sound.SoundContainer;

@Environment(EnvType.CLIENT)
public class FileSoundContainer implements SoundContainer {
    private final Sound sound;
    private final int weight;

    FileSoundContainer(Sound var1, int var2) {
        this.sound = var1;
        this.weight = var2;
    }

    @Override
    public int getWeight() {
        return this.weight;
    }

    public Sound get() {
        return new Sound(this.sound);
    }
}

