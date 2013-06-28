package net.minecraft.client.resource.metadata;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class AnimationFrameResourceMetadata {
    private final int index;
    private final int time;

    public AnimationFrameResourceMetadata(int var1) {
        this(var1, -1);
    }

    public AnimationFrameResourceMetadata(int var1, int var2) {
        this.index = var1;
        this.time = var2;
    }

    public boolean usesDefaultFrameTime() {
        return this.time == -1;
    }

    public int getTime() {
        return this.time;
    }

    public int getIndex() {
        return this.index;
    }
}

