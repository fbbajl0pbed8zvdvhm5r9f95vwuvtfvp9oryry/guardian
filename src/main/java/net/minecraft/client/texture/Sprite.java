package net.minecraft.client.texture;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Arrays;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1058$class_4727;
import net.minecraft.class_1058$class_4728;
import net.minecraft.class_4723;
import net.minecraft.class_4725;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.resource.metadata.AnimationFrameResourceMetadata;
import net.minecraft.client.resource.metadata.AnimationResourceMetadata;
import net.minecraft.util.Identifier;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;

@Environment(EnvType.CLIENT)
public class Sprite implements AutoCloseable {
    private final SpriteAtlasTexture field_21750;
    private final class_1058$class_4727 field_21751;
    private final AnimationResourceMetadata animationMetadata;
    protected final NativeImage[] images;
    private final int[] frameXs;
    private final int[] frameYs;
    @Nullable
    private final class_1058$class_4728 field_21752;
    private final int x;
    private final int y;
    private final float uMin;
    private final float uMax;
    private final float vMin;
    private final float vMax;
    private int frameIndex;
    private int frameTicks;

    protected Sprite(SpriteAtlasTexture spriteAtlasTexture, class_1058$class_4727 lvt2, int i, int j, int k, int l, int m, NativeImage nativeImage) {
        this.field_21750 = spriteAtlasTexture;
        AnimationResourceMetadata animationResourceMetadata = class_1058$class_4727.method_24122(lvt2);
        int n = class_1058$class_4727.method_24124(lvt2);
        int o = class_1058$class_4727.method_24126(lvt2);
        this.x = l;
        this.y = m;
        this.uMin = (float)l / j;
        this.uMax = (float)(l + n) / j;
        this.vMin = (float)m / k;
        this.vMax = (float)(m + o) / k;
        int p = nativeImage.getWidth() / animationResourceMetadata.getWidth(n);
        int q = nativeImage.getHeight() / animationResourceMetadata.getHeight(o);
        if (animationResourceMetadata.getFrameCount() > 0) {
            int r = animationResourceMetadata.getFrameIndexSet().stream().max(Integer::compareTo).get() + 1;
            this.frameXs = new int[r];
            this.frameYs = new int[r];
            Arrays.fill(this.frameXs, -1);
            Arrays.fill(this.frameYs, -1);

            for (int s : animationResourceMetadata.getFrameIndexSet()) {
                if (s >= p * q) {
                    throw new RuntimeException("invalid frameindex " + s);
                }

                int t = s / p;
                int u = s % p;
                this.frameXs[s] = u;
                this.frameYs[s] = t;
            }
        } else {
            List<AnimationFrameResourceMetadata> list = Lists.newArrayList();
            int v = p * q;
            this.frameXs = new int[v];
            this.frameYs = new int[v];

            for (int w = 0; w < q; w++) {
                for (int x = 0; x < p; x++) {
                    int y = w * p + x;
                    this.frameXs[y] = x;
                    this.frameYs[y] = w;
                    list.add(new AnimationFrameResourceMetadata(y, -1));
                }
            }

            animationResourceMetadata = new AnimationResourceMetadata(
                list, n, o, animationResourceMetadata.getDefaultFrameTime(), animationResourceMetadata.shouldInterpolate()
            );
        }

        this.field_21751 = new class_1058$class_4727(class_1058$class_4727.method_24127(lvt2), n, o, animationResourceMetadata);
        this.animationMetadata = animationResourceMetadata;

        try {
            try {
                this.images = class_4725.method_24102(nativeImage, i);
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.create(throwable, "Generating mipmaps for frame");
                CrashReportSection crashReportSection = crashReport.addElement("Frame being iterated");
                crashReportSection.add("First frame", () -> {
                    StringBuilder stringBuilder = new StringBuilder();
                    if (stringBuilder.length() > 0) {
                        stringBuilder.append(", ");
                    }

                    stringBuilder.append(nativeImage.getWidth()).append("x").append(nativeImage.getHeight());
                    return stringBuilder.toString();
                });
                throw new CrashException(crashReport);
            }
        } catch (Throwable throwable2) {
            CrashReport crashReport2 = CrashReport.create(throwable2, "Applying mipmap");
            CrashReportSection crashReportSection2 = crashReport2.addElement("Sprite being mipmapped");
            crashReportSection2.add("Sprite name", () -> this.getId().toString());
            crashReportSection2.add("Sprite size", () -> this.getWidth() + " x " + this.getHeight());
            crashReportSection2.add("Sprite frames", () -> this.getFrameCount() + " frames");
            crashReportSection2.add("Mipmap levels", i);
            throw new CrashException(crashReport2);
        }

        if (animationResourceMetadata.shouldInterpolate()) {
            this.field_21752 = new class_1058$class_4728(this, lvt2, i);
        } else {
            this.field_21752 = null;
        }
    }

    private void upload(int frame) {
        int i = this.frameXs[frame] * class_1058$class_4727.method_24124(this.field_21751);
        int j = this.frameYs[frame] * class_1058$class_4727.method_24126(this.field_21751);
        this.upload(i, j, this.images);
    }

    private void upload(int frameX, int frameY, NativeImage[] output) {
        for (int i = 0; i < this.images.length; i++) {
            output[i]
                .upload(
                    i,
                    this.x >> i,
                    this.y >> i,
                    frameX >> i,
                    frameY >> i,
                    class_1058$class_4727.method_24124(this.field_21751) >> i,
                    class_1058$class_4727.method_24126(this.field_21751) >> i,
                    this.images.length > 1,
                    false
                );
        }
    }

    public int getWidth() {
        return class_1058$class_4727.method_24124(this.field_21751);
    }

    public int getHeight() {
        return class_1058$class_4727.method_24126(this.field_21751);
    }

    public float getMinU() {
        return this.uMin;
    }

    public float getMaxU() {
        return this.uMax;
    }

    public float getFrameU(double frame) {
        float f = this.uMax - this.uMin;
        return this.uMin + f * (float)frame / 16.0F;
    }

    public float getMinV() {
        return this.vMin;
    }

    public float getMaxV() {
        return this.vMax;
    }

    public float getFrameV(double frame) {
        float f = this.vMax - this.vMin;
        return this.vMin + f * (float)frame / 16.0F;
    }

    public Identifier getId() {
        return class_1058$class_4727.method_24127(this.field_21751);
    }

    public SpriteAtlasTexture method_24119() {
        return this.field_21750;
    }

    public int getFrameCount() {
        return this.frameXs.length;
    }

    public void destroy() {
        for (NativeImage nativeImage : this.images) {
            if (nativeImage != null) {
                nativeImage.close();
            }
        }

        if (this.field_21752 != null) {
            this.field_21752.close();
        }
    }

    @Override
    public String toString() {
        int i = this.frameXs.length;
        return "TextureAtlasSprite{name='"
            + class_1058$class_4727.method_24127(this.field_21751)
            + '\''
            + ", frameCount="
            + i
            + ", x="
            + this.x
            + ", y="
            + this.y
            + ", height="
            + class_1058$class_4727.method_24126(this.field_21751)
            + ", width="
            + class_1058$class_4727.method_24124(this.field_21751)
            + ", u0="
            + this.uMin
            + ", u1="
            + this.uMax
            + ", v0="
            + this.vMin
            + ", v1="
            + this.vMax
            + '}';
    }

    public boolean isPixelTransparent(int frame, int x, int y) {
        return (
                this.images[0]
                            .getPixelRgba(
                                x + this.frameXs[frame] * class_1058$class_4727.method_24124(this.field_21751),
                                y + this.frameYs[frame] * class_1058$class_4727.method_24126(this.field_21751)
                            )
                        >> 24
                    & 0xFF
            )
            == 0;
    }

    public void upload() {
        this.upload(0);
    }

    private float getFrameDeltaFactor() {
        float f = class_1058$class_4727.method_24124(this.field_21751) / (this.uMax - this.uMin);
        float g = class_1058$class_4727.method_24126(this.field_21751) / (this.vMax - this.vMin);
        return Math.max(g, f);
    }

    public float getAnimationFrameDelta() {
        return 4.0F / this.getFrameDeltaFactor();
    }

    public void tickAnimation() {
        this.frameTicks++;
        if (this.frameTicks >= this.animationMetadata.getFrameTime(this.frameIndex)) {
            int i = this.animationMetadata.getFrameIndex(this.frameIndex);
            int j = this.animationMetadata.getFrameCount() == 0 ? this.getFrameCount() : this.animationMetadata.getFrameCount();
            this.frameIndex = (this.frameIndex + 1) % j;
            this.frameTicks = 0;
            int k = this.animationMetadata.getFrameIndex(this.frameIndex);
            if (i != k && k >= 0 && k < this.getFrameCount()) {
                this.upload(k);
            }
        } else if (this.field_21752 != null) {
            if (!RenderSystem.isOnRenderThread()) {
                RenderSystem.recordRenderCall(() -> class_1058$class_4728.method_24131(autoCloseable));
            } else {
                class_1058$class_4728.method_24131(this.field_21752);
            }
        }
    }

    public boolean isAnimated() {
        return this.animationMetadata.getFrameCount() > 1;
    }

    public VertexConsumer method_24108(VertexConsumer vertexConsumer) {
        return new class_4723(vertexConsumer, this);
    }
}

