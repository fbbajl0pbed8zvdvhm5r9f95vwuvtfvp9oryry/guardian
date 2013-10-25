package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public abstract class MovingSoundInstance extends AbstractSoundInstance implements TickableSoundInstance {
    protected boolean done = false;

    protected MovingSoundInstance(Identifier var1) {
        super(var1);
    }

    @Override
    public boolean isDone() {
        return this.done;
    }
}

