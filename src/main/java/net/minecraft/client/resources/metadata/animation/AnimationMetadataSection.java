package net.minecraft.client.resources.metadata.animation;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class AnimationMetadataSection {
    public static final AnimationMetadataSectionSerializer SERIALIZER = new AnimationMetadataSectionSerializer();
    public static final String SECTION_NAME = "animation";
    public static final int DEFAULT_FRAME_TIME = 1;
    public static final int UNKNOWN_SIZE = -1;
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
            throw new IllegalArgumentException(String.format(Locale.ROOT, "Image size %s,%s is not multiply of frame size %s,%s", width, height, i, j));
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

    public int getDefaultFrameTime() {
        return this.defaultFrameTime;
    }

    public boolean isInterpolatedFrames() {
        return this.interpolatedFrames;
    }

    public void forEachFrame(AnimationMetadataSection.FrameOutput output) {
        for (AnimationFrame animationFrame : this.frames) {
            output.accept(animationFrame.getIndex(), animationFrame.getTime(this.defaultFrameTime));
        }
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface FrameOutput {
        void accept(int index, int time);
    }
}

