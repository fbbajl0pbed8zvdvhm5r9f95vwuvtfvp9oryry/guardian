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

    protected TextureAtlasSprite(
        TextureAtlas atlas, TextureAtlasSprite.Info spriteInfo, int mipLevel, int storageX, int storageY, int x, int y, NativeImage image
    ) {
        this.atlas = atlas;
        this.width = spriteInfo.width;
        this.height = spriteInfo.height;
        this.name = spriteInfo.name;
        this.x = x;
        this.y = y;
        this.u0 = (float)x / storageX;
        this.u1 = (float)(x + this.width) / storageX;
        this.v0 = (float)y / storageY;
        this.v1 = (float)(y + this.height) / storageY;
        this.animatedTexture = this.createTicker(spriteInfo, image.getWidth(), image.getHeight(), mipLevel);

        try {
            try {
                this.mainImage = MipmapGenerator.generateMipLevels(image, mipLevel);
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.forThrowable(throwable, "Generating mipmaps for frame");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Frame being iterated");
                crashReportCategory.setDetail("First frame", () -> {
                    StringBuilder stringBuilder = new StringBuilder();
                    if (stringBuilder.length() > 0) {
                        stringBuilder.append(", ");
                    }

                    stringBuilder.append(image.getWidth()).append("x").append(image.getHeight());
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
            crashReportCategory2.setDetail("Mipmap levels", mipLevel);
            throw new ReportedException(crashReport2);
        }
    }

    private int getFrameCount() {
        return this.animatedTexture != null ? this.animatedTexture.frames.size() : 1;
    }

    @Nullable
    private TextureAtlasSprite.AnimatedTexture createTicker(TextureAtlasSprite.Info spriteInfo, int imageWidth, int imageHeight, int mipLevel) {
        AnimationMetadataSection animationMetadataSection = spriteInfo.metadata;
        int i = imageWidth / animationMetadataSection.getFrameWidth(spriteInfo.width);
        int j = imageHeight / animationMetadataSection.getFrameHeight(spriteInfo.height);
        int k = i * j;
        List<TextureAtlasSprite.FrameInfo> list = Lists.newArrayList();
        animationMetadataSection.forEachFrame((index, time) -> list.add(new TextureAtlasSprite.FrameInfo(index, time)));
        if (list.isEmpty()) {
            for (int l = 0; l < k; l++) {
                list.add(new TextureAtlasSprite.FrameInfo(l, animationMetadataSection.getDefaultFrameTime()));
            }
        } else {
            int m = 0;
            IntSet intSet = new IntOpenHashSet();

            for (Iterator<TextureAtlasSprite.FrameInfo> iterator = list.iterator(); iterator.hasNext(); m++) {
                TextureAtlasSprite.FrameInfo frameInfo = iterator.next();
                boolean bl = true;
                if (frameInfo.time <= 0) {
                    LOGGER.warn("Invalid frame duration on sprite {} frame {}: {}", this.name, m, frameInfo.time);
                    bl = false;
                }

                if (frameInfo.index < 0 || frameInfo.index >= k) {
                    LOGGER.warn("Invalid frame index on sprite {} frame {}: {}", this.name, m, frameInfo.index);
                    bl = false;
                }

                if (bl) {
                    intSet.add(frameInfo.index);
                } else {
                    iterator.remove();
                }
            }

            int[] is = IntStream.range(0, k).filter(ix -> !intSet.contains(ix)).toArray();
            if (is.length > 0) {
                LOGGER.warn("Unused frames in sprite {}: {}", this.name, Arrays.toString(is));
            }
        }

        if (list.size() <= 1) {
            return null;
        }

        TextureAtlasSprite.InterpolationData interpolationData = animationMetadataSection.isInterpolatedFrames()
            ? new TextureAtlasSprite.InterpolationData(spriteInfo, mipLevel)
            : null;
        return new TextureAtlasSprite.AnimatedTexture(ImmutableList.copyOf(list), i, interpolationData);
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
     * @return the width of this sprite, in pixels
     */
    public int getWidth() {
        return this.width;
    }

    /**
     * @return the height of this sprite, in pixels
     */
    public int getHeight() {
        return this.height;
    }

    /**
     * @return the minimum U coordinate to use when rendering this sprite
     */
    public float getU0() {
        return this.u0;
    }

    /**
     * @return the maximum U coordinate to use when rendering this sprite
     */
    public float getU1() {
        return this.u1;
    }

    /**
     * @return the specified {@code u} coordinate relative to this sprite
     */
    public float getU(double u) {
        float f = this.u1 - this.u0;
        return this.u0 + f * (float)u / 16.0F;
    }

    public float getUOffset(float offset) {
        float f = this.u1 - this.u0;
        return (offset - this.u0) / f * 16.0F;
    }

    /**
     * @return the minimum V coordinate to use when rendering this sprite
     */
    public float getV0() {
        return this.v0;
    }

    /**
     * @return the maximum V coordinate to use when rendering this sprite
     */
    public float getV1() {
        return this.v1;
    }

    /**
     * @return the specified {@code v} coordinate relative to this sprite
     */
    public float getV(double v) {
        float f = this.v1 - this.v0;
        return this.v0 + f * (float)v / 16.0F;
    }

    public float getVOffset(float offset) {
        float f = this.v1 - this.v0;
        return (offset - this.v0) / f * 16.0F;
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

    public VertexConsumer wrap(VertexConsumer consumer) {
        return new SpriteCoordinateExpander(consumer, this);
    }

    @Environment(EnvType.CLIENT)
    class AnimatedTexture implements Tickable, AutoCloseable {
        int frame;
        int subFrame;
        final List<TextureAtlasSprite.FrameInfo> frames;
        private final int frameRowSize;
        @Nullable
        private final TextureAtlasSprite.InterpolationData interpolationData;

        AnimatedTexture(List<TextureAtlasSprite.FrameInfo> frames, int frameRowSize, @Nullable TextureAtlasSprite.InterpolationData interpolationData) {
            this.frames = frames;
            this.frameRowSize = frameRowSize;
            this.interpolationData = interpolationData;
        }

        int getFrameX(int frameIndex) {
            return frameIndex % this.frameRowSize;
        }

        int getFrameY(int frameIndex) {
            return frameIndex / this.frameRowSize;
        }

        private void uploadFrame(int frameIndex) {
            int i = this.getFrameX(frameIndex) * TextureAtlasSprite.this.width;
            int j = this.getFrameY(frameIndex) * TextureAtlasSprite.this.height;
            TextureAtlasSprite.this.upload(i, j, TextureAtlasSprite.this.mainImage);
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
            return this.frames.stream().mapToInt(frame -> frame.index).distinct();
        }
    }

    @Environment(EnvType.CLIENT)
    static class FrameInfo {
        final int index;
        final int time;

        FrameInfo(int index, int time) {
            this.index = index;
            this.time = time;
        }
    }

    @Environment(EnvType.CLIENT)
    public static final class Info {
        final ResourceLocation name;
        final int width;
        final int height;
        final AnimationMetadataSection metadata;

        public Info(ResourceLocation name, int width, int height, AnimationMetadataSection metadata) {
            this.name = name;
            this.width = width;
            this.height = height;
            this.metadata = metadata;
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

        InterpolationData(TextureAtlasSprite.Info spriteInfo, int mipLevel) {
            this.activeFrame = new NativeImage[mipLevel + 1];

            for (int i = 0; i < this.activeFrame.length; i++) {
                int j = spriteInfo.width >> i;
                int k = spriteInfo.height >> i;
                if (this.activeFrame[i] == null) {
                    this.activeFrame[i] = new NativeImage(j, k, false);
                }
            }
        }

        void uploadInterpolatedFrame(TextureAtlasSprite.AnimatedTexture texture) {
            TextureAtlasSprite.FrameInfo frameInfo = texture.frames.get(texture.frame);
            double d = 1.0 - (double)texture.subFrame / frameInfo.time;
            int i = frameInfo.index;
            int j = texture.frames.get((texture.frame + 1) % texture.frames.size()).index;
            if (i != j) {
                for (int k = 0; k < this.activeFrame.length; k++) {
                    int l = TextureAtlasSprite.this.width >> k;
                    int m = TextureAtlasSprite.this.height >> k;

                    for (int n = 0; n < m; n++) {
                        for (int o = 0; o < l; o++) {
                            int p = this.getPixel(texture, i, k, o, n);
                            int q = this.getPixel(texture, j, k, o, n);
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

        private int getPixel(TextureAtlasSprite.AnimatedTexture texture, int frameIndex, int mipLevel, int x, int y) {
            return TextureAtlasSprite.this.mainImage[mipLevel]
                .getPixelRGBA(
                    x + (texture.getFrameX(frameIndex) * TextureAtlasSprite.this.width >> mipLevel),
                    y + (texture.getFrameY(frameIndex) * TextureAtlasSprite.this.height >> mipLevel)
                );
        }

        /**
         * Mixes the {@code first} and {@code second} numbers in the {@code ratio}. Used to mix the colors of two pixels from adjacent frames in order to calculate the interpolated color value.
         * This is done by multiplying {@code first} by the ratio, {@code second} by the inverse of the ratio, and summing the results.
         */
        private int mix(double ratio, int first, int second) {
            return (int)(ratio * first + (1.0 - ratio) * second);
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

