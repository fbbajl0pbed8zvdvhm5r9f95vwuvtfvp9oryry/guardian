package net.minecraft.client.sound.instance;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.sound.SoundEvent;

@Environment(EnvType.CLIENT)
public abstract class AbstractTickableSoundInstance extends AbstractSoundInstance implements TickableSoundInstance {
    protected boolean done;

    protected AbstractTickableSoundInstance(SoundEvent soundEvent) {
        super(soundEvent);
    }

    @Override
    public boolean isStopped() {
        return this.done;
    }
}

