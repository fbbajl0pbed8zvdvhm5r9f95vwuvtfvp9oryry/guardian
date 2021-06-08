package net.minecraft.client.renderer.texture;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.renderer.SpriteCoordinateExpander;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.resources.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class TextureAtlasSprite implements AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger();
    private final TextureAtlas atlas;
    private final ResourceLocation name;
    final int width;
    final int height;
    protected final NativeImage[] mainImage;
    @Nullable
    private final TextureAtlasSprite.AnimatedTexture animatedTexture;
    private final int x;
    private final int y;
    private final float u0;
    private final float u1;
    private final float v0;
    private final float v1;

    protected TextureAtlasSprite(TextureAtlas textureAtlas, TextureAtlasSprite.Info info, int i, int j, int k, int l, int m, NativeImage nativeImage) {
        this.atlas = textureAtlas;
        this.width = info.width;
        this.height = info.height;
        this.name = info.name;
        this.x = l;
        this.y = m;
        this.u0 = (float)l / j;
        this.u1 = (float)(l + this.width) / j;
        this.v0 = (float)m / k;
        this.v1 = (float)(m + this.height) / k;
        this.animatedTexture = this.createTicker(info, nativeImage.getWidth(), nativeImage.getHeight(), i);

        try {
            try {
                this.mainImage = MipmapGenerator.generateMipLevels(nativeImage, i);
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.forThrowable(throwable, "Generating mipmaps for frame");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Frame being iterated");
                crashReportCategory.setDetail("First frame", () -> {
                    StringBuilder stringBuilder = new StringBuilder();
                    if (stringBuilder.length() > 0) {
                        stringBuilder.append(", ");
                    }

                    stringBuilder.append(nativeImage.getWidth()).append("x").append(nativeImage.getHeight());
                    return stringBuilder.toString();
                });
                throw new ReportedException(crashReport);
            }
        } catch (Throwable throwable2) {
            CrashReport crashReport2 = CrashReport.forThrowable(throwable2, "Applying mipmap");
            CrashReportCategory crashReportCategory2 = crashReport2.addCategory("Sprite being mipmapped");
            crashReportCategory2.setDetail("Sprite name", this.name::toString);
            crashReportCategory2.setDetail("Sprite size", () -> this.width + " x " + this.height);
            crashReportCategory2.setDetail("Sprite frames", () -> this.getFrameCount() + " frames");
            crashReportCategory2.setDetail("Mipmap levels", i);
            throw new ReportedException(crashReport2);
        }
    }

    private int getFrameCount() {
        return this.animatedTexture != null ? this.animatedTexture.frames.size() : 1;
    }

    @Nullable
    private TextureAtlasSprite.AnimatedTexture createTicker(TextureAtlasSprite.Info info, int i, int j, int k) {
        AnimationMetadataSection animationMetadataSection = info.metadata;
        int l = i / animationMetadataSection.getFrameWidth(info.width);
        int m = j / animationMetadataSection.getFrameHeight(info.height);
        int n = l * m;
        List<TextureAtlasSprite.FrameInfo> list = Lists.newArrayList();
        animationMetadataSection.forEachFrame((ix, jx) -> list.add(new TextureAtlasSprite.FrameInfo(ix, jx)));
        if (list.isEmpty()) {
            for (int o = 0; o < n; o++) {
                list.add(new TextureAtlasSprite.FrameInfo(o, animationMetadataSection.getDefaultFrameTime()));
            }
        } else {
            int p = 0;
            IntSet intSet = new IntOpenHashSet();

            for (Iterator<TextureAtlasSprite.FrameInfo> iterator = list.iterator(); iterator.hasNext(); p++) {
                TextureAtlasSprite.FrameInfo frameInfo = iterator.next();
                boolean bl = true;
                if (frameInfo.time <= 0) {
                    LOGGER.warn("Invalid frame duration on sprite {} frame {}: {}", this.name, p, frameInfo.time);
                    bl = false;
                }

                if (frameInfo.index < 0 || frameInfo.index >= n) {
                    LOGGER.warn("Invalid frame index on sprite {} frame {}: {}", this.name, p, frameInfo.index);
                    bl = false;
                }

                if (bl) {
                    intSet.add(frameInfo.index);
                } else {
                    iterator.remove();
                }
            }

            int[] is = IntStream.range(0, n).filter(ix -> !intSet.contains(ix)).toArray();
            if (is.length > 0) {
                LOGGER.warn("Unused frames in sprite {}: {}", this.name, Arrays.toString(is));
            }
        }

        if (list.size() <= 1) {
            return null;
        }

        TextureAtlasSprite.InterpolationData interpolationData = animationMetadataSection.isInterpolatedFrames()
            ? new TextureAtlasSprite.InterpolationData(info, k)
            : null;
        return new TextureAtlasSprite.AnimatedTexture(ImmutableList.copyOf(list), l, interpolationData);
    }

    void upload(int xOffset, int yOffset, NativeImage[] frames) {
        for (int i = 0; i < this.mainImage.length; i++) {
            frames[i].upload(i, this.x >> i, this.y >> i, xOffset >> i, yOffset >> i, this.width >> i, this.height >> i, this.mainImage.length > 1, false);
        }
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    /**
     * Returns the width of the icon, in pixels.
     */
    public int getWidth() {
        return this.width;
    }

    /**
     * Returns the height of the icon, in pixels.
     */
    public int getHeight() {
        return this.height;
    }

    /**
     * Returns the minimum U coordinate to use when rendering with this icon.
     */
    public float getU0() {
        return this.u0;
    }

    /**
     * Returns the maximum U coordinate to use when rendering with this icon.
     */
    public float getU1() {
        return this.u1;
    }

    /**
     * Gets a U coordinate on the icon. 0 returns uMin and 16 returns uMax. Other arguments return in-between values.
     */
    public float getU(double u) {
        float f = this.u1 - this.u0;
        return this.u0 + f * (float)u / 16.0F;
    }

    public float getUOffset(float f) {
        float g = this.u1 - this.u0;
        return (f - this.u0) / g * 16.0F;
    }

    /**
     * Returns the minimum V coordinate to use when rendering with this icon.
     */
    public float getV0() {
        return this.v0;
    }

    /**
     * Returns the maximum V coordinate to use when rendering with this icon.
     */
    public float getV1() {
        return this.v1;
    }

    /**
     * Gets a V coordinate on the icon. 0 returns vMin and 16 returns vMax. Other arguments return in-between values.
     */
    public float getV(double v) {
        float f = this.v1 - this.v0;
        return this.v0 + f * (float)v / 16.0F;
    }

    public float getVOffset(float f) {
        float g = this.v1 - this.v0;
        return (f - this.v0) / g * 16.0F;
    }

    public ResourceLocation getName() {
        return this.name;
    }

    public TextureAtlas atlas() {
        return this.atlas;
    }

    public IntStream getUniqueFrames() {
        return this.animatedTexture != null ? this.animatedTexture.getUniqueFrames() : IntStream.of(1);
    }

    @Override
    public void close() {
        for (NativeImage nativeImage : this.mainImage) {
            if (nativeImage != null) {
                nativeImage.close();
            }
        }

        if (this.animatedTexture != null) {
            this.animatedTexture.close();
        }
    }

    @Override
    public String toString() {
        return "TextureAtlasSprite{name='"
            + this.name
            + "', frameCount="
            + this.getFrameCount()
            + ", x="
            + this.x
            + ", y="
            + this.y
            + ", height="
            + this.height
            + ", width="
            + this.width
            + ", u0="
            + this.u0
            + ", u1="
            + this.u1
            + ", v0="
            + this.v0
            + ", v1="
            + this.v1
            + "}";
    }

    public boolean isTransparent(int frameIndex, int pixelX, int pixelY) {
        int i = pixelX;
        int j = pixelY;
        if (this.animatedTexture != null) {
            i += this.animatedTexture.getFrameX(frameIndex) * this.width;
            j += this.animatedTexture.getFrameY(frameIndex) * this.height;
        }

        return (this.mainImage[0].getPixelRGBA(i, j) >> 24 & 0xFF) == 0;
    }

    public void uploadFirstFrame() {
        if (this.animatedTexture != null) {
            this.animatedTexture.uploadFirstFrame();
        } else {
            this.upload(0, 0, this.mainImage);
        }
    }

    private float atlasSize() {
        float f = this.width / (this.u1 - this.u0);
        float g = this.height / (this.v1 - this.v0);
        return Math.max(g, f);
    }

    public float uvShrinkRatio() {
        return 4.0F / this.atlasSize();
    }

    @Nullable
    public Tickable getAnimationTicker() {
        return this.animatedTexture;
    }

    public VertexConsumer wrap(VertexConsumer buffer) {
        return new SpriteCoordinateExpander(buffer, this);
    }

    @Environment(EnvType.CLIENT)
    class AnimatedTexture implements Tickable, AutoCloseable {
        int frame;
        int subFrame;
        final List<TextureAtlasSprite.FrameInfo> frames;
        private final int frameRowSize;
        @Nullable
        private final TextureAtlasSprite.InterpolationData interpolationData;

        AnimatedTexture(List<TextureAtlasSprite.FrameInfo> list, int i, @Nullable TextureAtlasSprite.InterpolationData interpolationData) {
            this.frames = list;
            this.frameRowSize = i;
            this.interpolationData = interpolationData;
        }

        int getFrameX(int i) {
            return i % this.frameRowSize;
        }

        int getFrameY(int i) {
            return i / this.frameRowSize;
        }

        private void uploadFrame(int i) {
            int j = this.getFrameX(i) * TextureAtlasSprite.this.width;
            int k = this.getFrameY(i) * TextureAtlasSprite.this.height;
            TextureAtlasSprite.this.upload(j, k, TextureAtlasSprite.this.mainImage);
        }

        @Override
        public void close() {
            if (this.interpolationData != null) {
                this.interpolationData.close();
            }
        }

        @Override
        public void tick() {
            this.subFrame++;
            TextureAtlasSprite.FrameInfo frameInfo = this.frames.get(this.frame);
            if (this.subFrame >= frameInfo.time) {
                int i = frameInfo.index;
                this.frame = (this.frame + 1) % this.frames.size();
                this.subFrame = 0;
                int j = this.frames.get(this.frame).index;
                if (i != j) {
                    this.uploadFrame(j);
                }
            } else if (this.interpolationData != null) {
                if (!RenderSystem.isOnRenderThread()) {
                    RenderSystem.recordRenderCall(() -> this.interpolationData.uploadInterpolatedFrame(this));
                } else {
                    this.interpolationData.uploadInterpolatedFrame(this);
                }
            }
        }

        public void uploadFirstFrame() {
            this.uploadFrame(this.frames.get(0).index);
        }

        public IntStream getUniqueFrames() {
            return this.frames.stream().mapToInt(frameInfo -> frameInfo.index).distinct();
        }
    }

    @Environment(EnvType.CLIENT)
    static class FrameInfo {
        final int index;
        final int time;

        FrameInfo(int i, int j) {
            this.index = i;
            this.time = j;
        }
    }

    @Environment(EnvType.CLIENT)
    public static final class Info {
        final ResourceLocation name;
        final int width;
        final int height;
        final AnimationMetadataSection metadata;

        public Info(ResourceLocation resourceLocation, int i, int j, AnimationMetadataSection animationMetadataSection) {
            this.name = resourceLocation;
            this.width = i;
            this.height = j;
            this.metadata = animationMetadataSection;
        }

        public ResourceLocation name() {
            return this.name;
        }

        public int width() {
            return this.width;
        }

        public int height() {
            return this.height;
        }
    }

    @Environment(EnvType.CLIENT)
    final class InterpolationData implements AutoCloseable {
        private final NativeImage[] activeFrame;

        InterpolationData(TextureAtlasSprite.Info info, int i) {
            this.activeFrame = new NativeImage[i + 1];

            for (int j = 0; j < this.activeFrame.length; j++) {
                int k = info.width >> j;
                int l = info.height >> j;
                if (this.activeFrame[j] == null) {
                    this.activeFrame[j] = new NativeImage(k, l, false);
                }
            }
        }

        void uploadInterpolatedFrame(TextureAtlasSprite.AnimatedTexture animatedTexture) {
            TextureAtlasSprite.FrameInfo frameInfo = animatedTexture.frames.get(animatedTexture.frame);
            double d = 1.0 - (double)animatedTexture.subFrame / frameInfo.time;
            int i = frameInfo.index;
            int j = animatedTexture.frames.get((animatedTexture.frame + 1) % animatedTexture.frames.size()).index;
            if (i != j) {
                for (int k = 0; k < this.activeFrame.length; k++) {
                    int l = TextureAtlasSprite.this.width >> k;
                    int m = TextureAtlasSprite.this.height >> k;

                    for (int n = 0; n < m; n++) {
                        for (int o = 0; o < l; o++) {
                            int p = this.getPixel(animatedTexture, i, k, o, n);
                            int q = this.getPixel(animatedTexture, j, k, o, n);
                            int r = this.mix(d, p >> 16 & 0xFF, q >> 16 & 0xFF);
                            int s = this.mix(d, p >> 8 & 0xFF, q >> 8 & 0xFF);
                            int t = this.mix(d, p & 0xFF, q & 0xFF);
                            this.activeFrame[k].setPixelRGBA(o, n, p & 0xFF000000 | r << 16 | s << 8 | t);
                        }
                    }
                }

                TextureAtlasSprite.this.upload(0, 0, this.activeFrame);
            }
        }

        private int getPixel(TextureAtlasSprite.AnimatedTexture animatedTexture, int i, int j, int k, int l) {
            return TextureAtlasSprite.this.mainImage[j]
                .getPixelRGBA(
                    k + (animatedTexture.getFrameX(i) * TextureAtlasSprite.this.width >> j),
                    l + (animatedTexture.getFrameY(i) * TextureAtlasSprite.this.height >> j)
                );
        }

        private int mix(double ratio, int val1, int val2) {
            return (int)(ratio * val1 + (1.0 - ratio) * val2);
        }

        @Override
        public void close() {
            for (NativeImage nativeImage : this.activeFrame) {
                if (nativeImage != null) {
                    nativeImage.close();
                }
            }
        }
    }
}

