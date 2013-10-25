package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1901;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public abstract class AbstractSoundInstance implements SoundInstance {
    protected final Identifier identifier;
    protected float volume = 1.0F;
    protected float pitch = 1.0F;
    protected float x;
    protected float y;
    protected float z;
    protected boolean repeat = false;
    protected int repeatDelay = 0;
    protected class_1901 field_8143 = class_1901.LINEAR;

    protected AbstractSoundInstance(Identifier var1) {
        this.identifier = var1;
    }

    @Override
    public Identifier getIdentifier() {
        return this.identifier;
    }

    @Override
    public boolean isRepeatable() {
        return this.repeat;
    }

    @Override
    public int getRepeatDelay() {
        return this.repeatDelay;
    }

    @Override
    public float getVolume() {
        return this.volume;
    }

    @Override
    public float getPitch() {
        return this.pitch;
    }

    @Override
    public float getX() {
        return this.x;
    }

    @Override
    public float getY() {
        return this.y;
    }

    @Override
    public float getZ() {
        return this.z;
    }

    @Override
    public class_1901 method_7081() {
        return this.field_8143;
    }
}

