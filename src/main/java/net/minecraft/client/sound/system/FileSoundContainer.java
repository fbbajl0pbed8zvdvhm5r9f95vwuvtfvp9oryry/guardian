package net.minecraft.client.sound.system;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.SoundContainer;
import net.minecraft.sound.SoundEvent;

@Environment(EnvType.CLIENT)
public class FileSoundContainer implements SoundContainer<SoundEvent> {
    private final SoundEvent sound;
    private final int weight;

    FileSoundContainer(SoundEvent soundEvent, int i) {
        this.sound = soundEvent;
        this.weight = i;
    }

    @Override
    public int getWeight() {
        return this.weight;
    }

    public SoundEvent get() {
        return new SoundEvent(this.sound);
    }
}

