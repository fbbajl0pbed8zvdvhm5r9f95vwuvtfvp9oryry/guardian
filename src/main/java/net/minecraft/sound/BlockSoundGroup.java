package net.minecraft.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class BlockSoundGroup {
    public final String id;
    public final float volume;
    public final float pitch;

    public BlockSoundGroup(String var1, float var2, float var3) {
        this.id = var1;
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
    public String getHitId() {
        return "step." + this.id;
    }

    public String getStepId() {
        return "step." + this.id;
    }
}

