package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SoundContainerImpl implements SoundContainer<Sound> {
    private final Sound sound;
    private final int weight;

    SoundContainerImpl(Sound sound, int i) {
        this.sound = sound;
        this.weight = i;
    }

    @Override
    public int getWeight() {
        return this.weight;
    }

    public Sound getSound() {
        return new Sound(this.sound);
    }
}

