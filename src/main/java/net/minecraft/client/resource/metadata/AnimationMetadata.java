package net.minecraft.client.resource.metadata;

import com.google.common.collect.Sets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class AnimationMetadata implements ResourceMetadataSection {
    private final List frames;
    private final int frameWidth;
    private final int frameHeight;
    private final int defaultFrameTime;
    private final boolean interpolated;

    public AnimationMetadata(List var1, int var2, int var3, int var4, boolean var5) {
        this.frames = var1;
        this.frameWidth = var2;
        this.frameHeight = var3;
        this.defaultFrameTime = var4;
        this.interpolated = var5;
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

    public boolean isInterpolated() {
        return this.interpolated;
    }

    private AnimationFrame getFrame(int var1) {
        return (AnimationFrame)this.frames.get(var1);
    }

    public int getFrameTime(int var1) {
        AnimationFrame var2 = this.getFrame(var1);
        return var2.isTimeUnknown() ? this.defaultFrameTime : var2.getTime();
    }

    public boolean hasFrameTime(int var1) {
        return !((AnimationFrame)this.frames.get(var1)).isTimeUnknown();
    }

    public int getFrameIndex(int var1) {
        return ((AnimationFrame)this.frames.get(var1)).getIndex();
    }

    public Set getUniqueFrameIndices() {
        HashSet var1 = Sets.newHashSet();

        for (AnimationFrame var3 : this.frames) {
            var1.add(var3.getIndex());
        }

        return var1;
    }
}

