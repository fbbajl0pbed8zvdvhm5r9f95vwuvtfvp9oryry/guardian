package net.minecraft.client.resource.metadata;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class AnimationMetadata implements ResourceMetadataSection {
    private final List frames;
    private final int frameWidth;
    private final int frameHeight;
    private final int defaultFrameTime;

    public AnimationMetadata(List var1) {
        this(var1, -1, -1, 1);
    }

    public AnimationMetadata(List var1, int var2, int var3, int var4) {
        this.frames = var1;
        this.frameWidth = var2;
        this.frameHeight = var3;
        this.defaultFrameTime = var4;
    }

    public int getFrameHeight() {
        return this.frameHeight;
    }

    public int getFrameWidth() {
        return this.frameWidth;
    }

    public int getFrameCount() {
        return this.frames.size();
    }

    public int getDefaultFrameTime() {
        return this.defaultFrameTime;
    }

    public int getFrameTime(int var1) {
        AnimationFrame var2 = (AnimationFrame)this.frames.get(var1);
        return var2.isTimeUnknown() ? this.defaultFrameTime : var2.getTime();
    }

    public boolean hasFrameTime(int var1) {
        return !((AnimationFrame)this.frames.get(var1)).isTimeUnknown();
    }

    public int getFrameIndex(int var1) {
        return ((AnimationFrame)this.frames.get(var1)).getIndex();
    }
}

