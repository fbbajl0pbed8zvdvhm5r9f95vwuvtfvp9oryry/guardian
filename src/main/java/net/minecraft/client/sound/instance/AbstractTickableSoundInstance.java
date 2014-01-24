package net.minecraft.client.sound.instance;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;

@Environment(EnvType.CLIENT)
public abstract class AbstractTickableSoundInstance extends AbstractSoundInstance implements TickableSoundInstance {
    protected boolean done = false;

    protected AbstractTickableSoundInstance(Identifier var1) {
        super(var1);
    }

    @Override
    public boolean isStopped() {
        return this.done;
    }
}

