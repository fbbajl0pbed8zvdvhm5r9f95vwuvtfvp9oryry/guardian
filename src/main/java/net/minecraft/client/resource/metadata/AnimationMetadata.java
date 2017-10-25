package net.minecraft.client.resource.metadata;

import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.serializer.AnimationMetadataSerializer;

@Environment(EnvType.CLIENT)
public class AnimationMetadata {
    public static final AnimationMetadataSerializer SERIALIZER = new AnimationMetadataSerializer();
    private final List<AnimationFrame> frames;
    private final int frameWidth;
    private final int frameHeight;
    private final int defaultFrameTime;
    private final boolean interpolated;

    public AnimationMetadata(List<AnimationFrame> list, int i, int j, int k, boolean bl) {
        this.frames = list;
        this.frameWidth = i;
        this.frameHeight = j;
        this.defaultFrameTime = k;
        this.interpolated = bl;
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

    private AnimationFrame getFrame(int i) {
        return this.frames.get(i);
    }

    public int getFrameTime(int i) {
        AnimationFrame animationFrame = this.getFrame(i);
        return animationFrame.isTimeUnknown() ? this.defaultFrameTime : animationFrame.getTime();
    }

    public int getFrameIndex(int i) {
        return this.frames.get(i).getIndex();
    }

    public Set<Integer> getUniqueFrameIndices() {
        Set<Integer> set = Sets.newHashSet();

        for (AnimationFrame animationFrame : this.frames) {
            set.add(animationFrame.getIndex());
        }

        return set;
    }
}

