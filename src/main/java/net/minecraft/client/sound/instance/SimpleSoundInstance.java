package net.minecraft.client.sound.instance;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class SimpleSoundInstance extends AbstractSoundInstance {
    public static SimpleSoundInstance of(Identifier identifier, float f) {
        return new SimpleSoundInstance(identifier, 0.25F, f, false, 0, SoundInstance.Attenuation.NONE, 0.0F, 0.0F, 0.0F);
    }

    public static SimpleSoundInstance of(Identifier identifier) {
        return new SimpleSoundInstance(identifier, 1.0F, 1.0F, false, 0, SoundInstance.Attenuation.NONE, 0.0F, 0.0F, 0.0F);
    }

    public static SimpleSoundInstance of(Identifier identifier, float f, float g, float h) {
        return new SimpleSoundInstance(identifier, 4.0F, 1.0F, false, 0, SoundInstance.Attenuation.LINEAR, f, g, h);
    }

    public SimpleSoundInstance(Identifier identifier, float f, float g, float h, float i, float j) {
        this(identifier, f, g, false, 0, SoundInstance.Attenuation.LINEAR, h, i, j);
    }

    private SimpleSoundInstance(Identifier identifier, float f, float g, boolean bl, int i, SoundInstance.Attenuation attenuation, float h, float j, float k) {
        super(identifier);
        this.volume = f;
        this.pitch = g;
        this.x = h;
        this.y = j;
        this.z = k;
        this.looping = bl;
        this.period = i;
        this.attenuation = attenuation;
    }
}

