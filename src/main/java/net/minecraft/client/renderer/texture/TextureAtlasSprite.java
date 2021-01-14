package net.minecraft.client.renderer.texture;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Arrays;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.renderer.SpriteCoordinateExpander;
import net.minecraft.client.resources.metadata.animation.AnimationFrame;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class TextureAtlasSprite implements AutoCloseable {
    private final TextureAtlas atlas;
    private final TextureAtlasSprite.Info info;
    private final AnimationMetadataSection metadata;
    protected final NativeImage[] mainImage;
    private final int[] framesX;
    private final int[] framesY;
    @Nullable
    private final TextureAtlasSprite.InterpolationData interpolationData;
    private final int x;
    private final int y;
    private final float u0;
    private final float u1;
    private final float v0;
    private final float v1;
    private int frame;
    private int subFrame;

    protected TextureAtlasSprite(TextureAtlas atlas, TextureAtlasSprite.Info info, int i, int j, int k, int x, int y, NativeImage nativeImage) {
        this.atlas = atlas;
        AnimationMetadataSection animationMetadataSection = info.metadata;
        int l = info.width;
        int m = info.height;
        this.x = x;
        this.y = y;
        this.u0 = (float)x / j;
        this.u1 = (float)(x + l) / j;
        this.v0 = (float)y / k;
        this.v1 = (float)(y + m) / k;
        int n = nativeImage.getWidth() / animationMetadataSection.getFrameWidth(l);
        int o = nativeImage.getHeight() / animationMetadataSection.getFrameHeight(m);
        if (animationMetadataSection.getFrameCount() > 0) {
            int p = animationMetadataSection.getUniqueFrameIndices().stream().max(Integer::compareTo).get() + 1;
            this.framesX = new int[p];
            this.framesY = new int[p];
            Arrays.fill(this.framesX, -1);
            Arrays.fill(this.framesY, -1);

            for (int q : animationMetadataSection.getUniqueFrameIndices()) {
                if (q >= n * o) {
                    throw new RuntimeException("invalid frameindex " + q);
                }

                int r = q / n;
                int s = q % n;
                this.framesX[q] = s;
                this.framesY[q] = r;
            }
        } else {
            List<AnimationFrame> list = Lists.newArrayList();
            int t = n * o;
            this.framesX = new int[t];
            this.framesY = new int[t];

            for (int u = 0; u < o; u++) {
                for (int v = 0; v < n; v++) {
                    int w = u * n + v;
                    this.framesX[w] = v;
                    this.framesY[w] = u;
                    list.add(new AnimationFrame(w, -1));
                }
            }

            animationMetadataSection = new AnimationMetadataSection(
                list, l, m, animationMetadataSection.getDefaultFrameTime(), animationMetadataSection.isInterpolatedFrames()
            );
        }

        this.info = new TextureAtlasSprite.Info(info.name, l, m, animationMetadataSection);
        this.metadata = animationMetadataSection;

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
            crashReportCategory2.setDetail("Sprite name", () -> this.getName().toString());
            crashReportCategory2.setDetail("Sprite size", () -> this.getWidth() + " x " + this.getHeight());
            crashReportCategory2.setDetail("Sprite frames", () -> this.getFrameCount() + " frames");
            crashReportCategory2.setDetail("Mipmap levels", i);
            throw new ReportedException(crashReport2);
        }

        if (animationMetadataSection.isInterpolatedFrames()) {
            this.interpolationData = new TextureAtlasSprite.InterpolationData(info, i);
        } else {
            this.interpolationData = null;
        }
    }

    private void upload(int i) {
        int j = this.framesX[i] * this.info.width;
        int k = this.framesY[i] * this.info.height;
        this.upload(j, k, this.mainImage);
    }

    private void upload(int xOffset, int yOffset, NativeImage[] frames) {
        for (int i = 0; i < this.mainImage.length; i++) {
            frames[i]
                .upload(i, this.x >> i, this.y >> i, xOffset >> i, yOffset >> i, this.info.width >> i, this.info.height >> i, this.mainImage.length > 1, false);
        }
    }

    /**
     * Returns the width of the icon, in pixels.
     */
    public int getWidth() {
        return this.info.width;
    }

    /**
     * Returns the height of the icon, in pixels.
     */
    public int getHeight() {
        return this.info.height;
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

    public ResourceLocation getName() {
        return this.info.name;
    }

    public TextureAtlas atlas() {
        return this.atlas;
    }

    public int getFrameCount() {
        return this.framesX.length;
    }

    @Override
    public void close() {
        for (NativeImage nativeImage : this.mainImage) {
            if (nativeImage != null) {
                nativeImage.close();
            }
        }

        if (this.interpolationData != null) {
            this.interpolationData.close();
        }
    }

    @Override
    public String toString() {
        int i = this.framesX.length;
        return "TextureAtlasSprite{name='"
            + this.info.name
            + '\''
            + ", frameCount="
            + i
            + ", x="
            + this.x
            + ", y="
            + this.y
            + ", height="
            + this.info.height
            + ", width="
            + this.info.width
            + ", u0="
            + this.u0
            + ", u1="
            + this.u1
            + ", v0="
            + this.v0
            + ", v1="
            + this.v1
            + '}';
    }

    public boolean isTransparent(int frameIndex, int pixelX, int pixelY) {
        return (
                this.mainImage[0].getPixelRGBA(pixelX + this.framesX[frameIndex] * this.info.width, pixelY + this.framesY[frameIndex] * this.info.height) >> 24
                    & 0xFF
            )
            == 0;
    }

    public void uploadFirstFrame() {
        this.upload(0);
    }

    private float atlasSize() {
        float f = this.info.width / (this.u1 - this.u0);
        float g = this.info.height / (this.v1 - this.v0);
        return Math.max(g, f);
    }

    public float uvShrinkRatio() {
        return 4.0F / this.atlasSize();
    }

    public void cycleFrames() {
        this.subFrame++;
        if (this.subFrame >= this.metadata.getFrameTime(this.frame)) {
            int i = this.metadata.getFrameIndex(this.frame);
            int j = this.metadata.getFrameCount() == 0 ? this.getFrameCount() : this.metadata.getFrameCount();
            this.frame = (this.frame + 1) % j;
            this.subFrame = 0;
            int k = this.metadata.getFrameIndex(this.frame);
            if (i != k && k >= 0 && k < this.getFrameCount()) {
                this.upload(k);
            }
        } else if (this.interpolationData != null) {
            if (!RenderSystem.isOnRenderThread()) {
                RenderSystem.recordRenderCall(() -> interpolationData.uploadInterpolatedFrame());
            } else {
                this.interpolationData.uploadInterpolatedFrame();
            }
        }
    }

    public boolean isAnimation() {
        return this.metadata.getFrameCount() > 1;
    }

    public VertexConsumer wrap(VertexConsumer buffer) {
        return new SpriteCoordinateExpander(buffer, this);
    }

    @Environment(EnvType.CLIENT)
    public static final class Info {
        private final ResourceLocation name;
        private final int width;
        private final int height;
        private final AnimationMetadataSection metadata;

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

        private InterpolationData(TextureAtlasSprite.Info info, int i) {
            this.activeFrame = new NativeImage[i + 1];

            for (int j = 0; j < this.activeFrame.length; j++) {
                int k = info.width >> j;
                int l = info.height >> j;
                if (this.activeFrame[j] == null) {
                    this.activeFrame[j] = new NativeImage(k, l, false);
                }
            }
        }

        private void uploadInterpolatedFrame() {
            double d = 1.0 - (double)TextureAtlasSprite.this.subFrame / TextureAtlasSprite.this.metadata.getFrameTime(TextureAtlasSprite.this.frame);
            int i = TextureAtlasSprite.this.metadata.getFrameIndex(TextureAtlasSprite.this.frame);
            int j = TextureAtlasSprite.this.metadata.getFrameCount() == 0
                ? TextureAtlasSprite.this.getFrameCount()
                : TextureAtlasSprite.this.metadata.getFrameCount();
            int k = TextureAtlasSprite.this.metadata.getFrameIndex((TextureAtlasSprite.this.frame + 1) % j);
            if (i != k && k >= 0 && k < TextureAtlasSprite.this.getFrameCount()) {
                for (int l = 0; l < this.activeFrame.length; l++) {
                    int m = TextureAtlasSprite.this.info.width >> l;
                    int n = TextureAtlasSprite.this.info.height >> l;

                    for (int o = 0; o < n; o++) {
                        for (int p = 0; p < m; p++) {
                            int q = this.getPixel(i, l, p, o);
                            int r = this.getPixel(k, l, p, o);
                            int s = this.mix(d, q >> 16 & 0xFF, r >> 16 & 0xFF);
                            int t = this.mix(d, q >> 8 & 0xFF, r >> 8 & 0xFF);
                            int u = this.mix(d, q & 0xFF, r & 0xFF);
                            this.activeFrame[l].setPixelRGBA(p, o, q & 0xFF000000 | s << 16 | t << 8 | u);
                        }
                    }
                }

                TextureAtlasSprite.this.upload(0, 0, this.activeFrame);
            }
        }

        private int getPixel(int i, int j, int k, int l) {
            return TextureAtlasSprite.this.mainImage[j]
                .getPixelRGBA(
                    k + (TextureAtlasSprite.this.framesX[i] * TextureAtlasSprite.this.info.width >> j),
                    l + (TextureAtlasSprite.this.framesY[i] * TextureAtlasSprite.this.info.height >> j)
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

