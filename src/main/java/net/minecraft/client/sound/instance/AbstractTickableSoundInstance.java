package net.minecraft.client.sound.instance;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public abstract class AbstractTickableSoundInstance extends AbstractSoundInstance implements TickableSoundInstance {
    protected boolean done = false;

    protected AbstractTickableSoundInstance(Identifier identifier) {
        super(identifier);
    }

    @Override
    public boolean isStopped() {
        return this.done;
    }
}

