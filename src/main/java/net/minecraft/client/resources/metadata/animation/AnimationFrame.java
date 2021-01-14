package net.minecraft.client.resources.metadata.animation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class AnimationFrame {
    private final int index;
    private final int time;

    public AnimationFrame(int index) {
        this(index, -1);
    }

    public AnimationFrame(int index, int time) {
        this.index = index;
        this.time = time;
    }

    public boolean isTimeUnknown() {
        return this.time == -1;
    }

    public int getTime() {
        return this.time;
    }

    public int getIndex() {
        return this.index;
    }
}

