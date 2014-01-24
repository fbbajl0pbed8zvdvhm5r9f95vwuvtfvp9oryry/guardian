package net.minecraft.client.sound.instance;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;

@Environment(EnvType.CLIENT)
public class SimpleSoundInstance extends AbstractSoundInstance {
    public static SimpleSoundInstance of(Identifier var0, float var1) {
        return new SimpleSoundInstance(var0, 0.25F, var1, false, 0, SoundInstance__Attenuation.NONE, 0.0F, 0.0F, 0.0F);
    }

    public static SimpleSoundInstance of(Identifier var0) {
        return new SimpleSoundInstance(var0, 1.0F, 1.0F, false, 0, SoundInstance__Attenuation.NONE, 0.0F, 0.0F, 0.0F);
    }

    public static SimpleSoundInstance of(Identifier var0, float var1, float var2, float var3) {
        return new SimpleSoundInstance(var0, 4.0F, 1.0F, false, 0, SoundInstance__Attenuation.LINEAR, var1, var2, var3);
    }

    public SimpleSoundInstance(Identifier var1, float var2, float var3, float var4, float var5, float var6) {
        this(var1, var2, var3, false, 0, SoundInstance__Attenuation.LINEAR, var4, var5, var6);
    }

    private SimpleSoundInstance(
        Identifier var1, float var2, float var3, boolean var4, int var5, SoundInstance__Attenuation var6, float var7, float var8, float var9
    ) {
        super(var1);
        this.volume = var2;
        this.pitch = var3;
        this.x = var7;
        this.y = var8;
        this.z = var9;
        this.looping = var4;
        this.period = var5;
        this.attenuation = var6;
    }
}

