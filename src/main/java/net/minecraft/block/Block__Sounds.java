package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class Block__Sounds {
    public final String key;
    public final float volume;
    public final float pitch;

    public Block__Sounds(String var1, float var2, float var3) {
        this.key = var1;
        this.volume = var2;
        this.pitch = var3;
    }

    public float getVolume() {
        return this.volume;
    }

    public float getPitch() {
        return this.pitch;
    }

    @Environment(EnvType.CLIENT)
    public String getBreaking() {
        return "step." + this.key;
    }

    public String getStepping() {
        return "step." + this.key;
    }
}

