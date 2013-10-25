package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SoundContainerImpl implements SoundContainer {
    private final Sound sound;
    private final int weight;

    SoundContainerImpl(Sound var1, int var2) {
        this.sound = var1;
        this.weight = var2;
    }

    @Override
    public int getWeight() {
        return this.weight;
    }

    public Sound getSound() {
        return new Sound(this.sound);
    }
}

