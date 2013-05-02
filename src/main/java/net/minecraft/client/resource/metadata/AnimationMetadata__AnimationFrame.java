package net.minecraft.client.resource.metadata;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class AnimationMetadata__AnimationFrame {
    private final int index;
    private final int time;

    private AnimationMetadata__AnimationFrame(int var1, int var2) {
        this.index = var1;
        this.time = var2;
    }
}

