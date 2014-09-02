package net.minecraft.world.border;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public enum WorldBorderStage {
    GROWING(4259712),
    SHRINKING(16724016),
    STATIONARY(2138367);

    private final int color;

    WorldBorderStage(int var3) {
        this.color = var3;
    }

    @Environment(EnvType.CLIENT)
    public int getColor() {
        return this.color;
    }
}

