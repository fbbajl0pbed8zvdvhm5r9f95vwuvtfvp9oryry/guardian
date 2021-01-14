package net.minecraft.client.resources.metadata.animation;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class AnimationMetadataSection {
    public static final AnimationMetadataSectionSerializer SERIALIZER = new AnimationMetadataSectionSerializer();
    public static final AnimationMetadataSection EMPTY = new AnimationMetadataSection(Lists.newArrayList(), -1, -1, 1, false) {
        @Override
        public Pair<Integer, Integer> getFrameSize(int width, int height) {
            return Pair.of(width, height);
        }
    };
    private final List<AnimationFrame> frames;
    private final int frameWidth;
    private final int frameHeight;
    private final int defaultFrameTime;
    private final boolean interpolatedFrames;

    public AnimationMetadataSection(List<AnimationFrame> frames, int frameWidth, int frameHeight, int defaultFrameTime, boolean interpolatedFrames) {
        this.frames = frames;
        this.frameWidth = frameWidth;
        this.frameHeight = frameHeight;
        this.defaultFrameTime = defaultFrameTime;
        this.interpolatedFrames = interpolatedFrames;
    }

    private static boolean isDivisionInteger(int valMul, int val) {
        return valMul / val * val == valMul;
    }

    public Pair<Integer, Integer> getFrameSize(int width, int height) {
        Pair<Integer, Integer> pair = this.calculateFrameSize(width, height);
        int i = pair.getFirst();
        int j = pair.getSecond();
        if (isDivisionInteger(width, i) && isDivisionInteger(height, j)) {
            return pair;
        } else {
            throw new IllegalArgumentException(String.format("Image size %s,%s is not multiply of frame size %s,%s", width, height, i, j));
        }
    }

    private Pair<Integer, Integer> calculateFrameSize(int defWidth, int defHeight) {
        if (this.frameWidth != -1) {
            return this.frameHeight != -1 ? Pair.of(this.frameWidth, this.frameHeight) : Pair.of(this.frameWidth, defHeight);
        }

        if (this.frameHeight != -1) {
            return Pair.of(defWidth, this.frameHeight);
        }

        int i = Math.min(defWidth, defHeight);
        return Pair.of(i, i);
    }

    public int getFrameHeight(int defHeight) {
        return this.frameHeight == -1 ? defHeight : this.frameHeight;
    }

    public int getFrameWidth(int defWidth) {
        return this.frameWidth == -1 ? defWidth : this.frameWidth;
    }

    public int getFrameCount() {
        return this.frames.size();
    }

    public int getDefaultFrameTime() {
        return this.defaultFrameTime;
    }

    public boolean isInterpolatedFrames() {
        return this.interpolatedFrames;
    }

    private AnimationFrame getFrame(int animationIndex) {
        return this.frames.get(animationIndex);
    }

    public int getFrameTime(int animationIndex) {
        AnimationFrame animationFrame = this.getFrame(animationIndex);
        return animationFrame.isTimeUnknown() ? this.defaultFrameTime : animationFrame.getTime();
    }

    public int getFrameIndex(int animationIndex) {
        return this.frames.get(animationIndex).getIndex();
    }

    public Set<Integer> getUniqueFrameIndices() {
        Set<Integer> set = Sets.newHashSet();

        for (AnimationFrame animationFrame : this.frames) {
            set.add(animationFrame.getIndex());
        }

        return set;
    }
}

