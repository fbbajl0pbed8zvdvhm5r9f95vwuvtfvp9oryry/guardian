package net.minecraft.client.render.texture;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.PngInfo;
import com.mojang.datafixers.util.Pair;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.AnimationFrame;
import net.minecraft.client.resource.metadata.AnimationMetadata;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.util.Utils;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;

@Environment(EnvType.CLIENT)
public class TextureAtlasSprite {
    private final Identifier name;
    protected final int width;
    protected final int height;
    protected NativeImage[] mainImage;
    @Nullable
    protected int[] framesX;
    @Nullable
    protected int[] framesY;
    protected NativeImage[] activeImage;
    private AnimationMetadata animation;
    protected int x;
    protected int y;
    private float uMin;
    private float uMax;
    private float vMin;
    private float vMax;
    protected int activeFrame;
    protected int frameTicks;
    private static final float[] f_52676814 = Utils.make(new float[256], fs -> {
        for (int i = 0; i < fs.length; i++) {
            fs[i] = (float)Math.pow(i / 255.0F, 2.2);
        }
    });

    protected TextureAtlasSprite(Identifier identifier, int i, int j) {
        this.name = identifier;
        this.width = i;
        this.height = j;
    }

    protected TextureAtlasSprite(Identifier identifier, PngInfo pngInfo, @Nullable AnimationMetadata animationMetadata) {
        this.name = identifier;
        if (animationMetadata != null) {
            Pair<Integer, Integer> pair = m_44811966(animationMetadata.getFrameWidth(), animationMetadata.getFrameHeight(), pngInfo.width, pngInfo.height);
            this.width = pair.getFirst();
            this.height = pair.getSecond();
            if (!m_74838409(pngInfo.width, this.width) || !m_74838409(pngInfo.height, this.height)) {
                throw new IllegalArgumentException(
                    String.format("Image size %s,%s is not multiply of frame size %s,%s", this.width, this.height, pngInfo.width, pngInfo.height)
                );
            }
        } else {
            this.width = pngInfo.width;
            this.height = pngInfo.height;
        }

        this.animation = animationMetadata;
    }

    private static Pair<Integer, Integer> m_44811966(int i, int j, int k, int l) {
        if (i != -1) {
            return j != -1 ? Pair.of(i, j) : Pair.of(i, l);
        }

        if (j != -1) {
            return Pair.of(k, j);
        }

        int m = Math.min(k, l);
        return Pair.of(m, m);
    }

    private static boolean m_74838409(int i, int j) {
        return i / j * j == i;
    }

    private void m_02433110(int i) {
        NativeImage[] nativeImages = new NativeImage[i + 1];
        nativeImages[0] = this.mainImage[0];
        if (i > 0) {
            boolean bl = false;

            label71:
            for (int j = 0; j < this.mainImage[0].getWidth(); j++) {
                for (int k = 0; k < this.mainImage[0].getHeight(); k++) {
                    if (this.mainImage[0].getPixelRGBA(j, k) >> 24 == 0) {
                        bl = true;
                        break label71;
                    }
                }
            }

            for (int l = 1; l <= i; l++) {
                if (this.mainImage.length > l && this.mainImage[l] != null) {
                    nativeImages[l] = this.mainImage[l];
                } else {
                    NativeImage nativeImage = nativeImages[l - 1];
                    NativeImage nativeImage2 = new NativeImage(nativeImage.getWidth() >> 1, nativeImage.getHeight() >> 1, false);
                    int m = nativeImage2.getWidth();
                    int n = nativeImage2.getHeight();

                    for (int o = 0; o < m; o++) {
                        for (int p = 0; p < n; p++) {
                            nativeImage2.setPixelRGBA(
                                o,
                                p,
                                m_81782382(
                                    nativeImage.getPixelRGBA(o * 2 + 0, p * 2 + 0),
                                    nativeImage.getPixelRGBA(o * 2 + 1, p * 2 + 0),
                                    nativeImage.getPixelRGBA(o * 2 + 0, p * 2 + 1),
                                    nativeImage.getPixelRGBA(o * 2 + 1, p * 2 + 1),
                                    bl
                                )
                            );
                        }
                    }

                    nativeImages[l] = nativeImage2;
                }
            }

            for (int q = i + 1; q < this.mainImage.length; q++) {
                if (this.mainImage[q] != null) {
                    this.mainImage[q].close();
                }
            }
        }

        this.mainImage = nativeImages;
    }

    private static int m_81782382(int i, int j, int k, int l, boolean bl) {
        if (bl) {
            float f = 0.0F;
            float g = 0.0F;
            float h = 0.0F;
            float m = 0.0F;
            if (i >> 24 != 0) {
                f += m_48935667(i >> 24);
                g += m_48935667(i >> 16);
                h += m_48935667(i >> 8);
                m += m_48935667(i >> 0);
            }

            if (j >> 24 != 0) {
                f += m_48935667(j >> 24);
                g += m_48935667(j >> 16);
                h += m_48935667(j >> 8);
                m += m_48935667(j >> 0);
            }

            if (k >> 24 != 0) {
                f += m_48935667(k >> 24);
                g += m_48935667(k >> 16);
                h += m_48935667(k >> 8);
                m += m_48935667(k >> 0);
            }

            if (l >> 24 != 0) {
                f += m_48935667(l >> 24);
                g += m_48935667(l >> 16);
                h += m_48935667(l >> 8);
                m += m_48935667(l >> 0);
            }

            f /= 4.0F;
            g /= 4.0F;
            h /= 4.0F;
            m /= 4.0F;
            int n = (int)(Math.pow(f, 0.45454545454545453) * 255.0);
            int o = (int)(Math.pow(g, 0.45454545454545453) * 255.0);
            int p = (int)(Math.pow(h, 0.45454545454545453) * 255.0);
            int q = (int)(Math.pow(m, 0.45454545454545453) * 255.0);
            if (n < 96) {
                n = 0;
            }

            return n << 24 | o << 16 | p << 8 | q;
        } else {
            int r = m_48241586(i, j, k, l, 24);
            int s = m_48241586(i, j, k, l, 16);
            int t = m_48241586(i, j, k, l, 8);
            int u = m_48241586(i, j, k, l, 0);
            return r << 24 | s << 16 | t << 8 | u;
        }
    }

    private static int m_48241586(int i, int j, int k, int l, int m) {
        float f = m_48935667(i >> m);
        float g = m_48935667(j >> m);
        float h = m_48935667(k >> m);
        float n = m_48935667(l >> m);
        float o = (float)((float)Math.pow((f + g + h + n) * 0.25, 0.45454545454545453));
        return (int)(o * 255.0);
    }

    private static float m_48935667(int i) {
        return f_52676814[i & 0xFF];
    }

    private void expandFrames(int i) {
        int j = 0;
        int k = 0;
        if (this.framesX != null) {
            j = this.framesX[i] * this.width;
            k = this.framesY[i] * this.height;
        }

        this.m_56683117(j, k, this.mainImage);
    }

    private void m_56683117(int i, int j, NativeImage[] nativeImages) {
        for (int k = 0; k < this.mainImage.length; k++) {
            nativeImages[k].upload(k, this.x >> k, this.y >> k, i >> k, j >> k, this.width >> k, this.height >> k, this.mainImage.length > 1);
        }
    }

    public void init(int i, int j, int k, int l) {
        this.x = k;
        this.y = l;
        this.uMin = (float)k / i;
        this.uMax = (float)(k + this.width) / i;
        this.vMin = (float)l / j;
        this.vMax = (float)(l + this.height) / j;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public float getUMin() {
        return this.uMin;
    }

    public float getUMax() {
        return this.uMax;
    }

    public float getU(double d) {
        float f = this.uMax - this.uMin;
        return this.uMin + f * (float)d / 16.0F;
    }

    public float normalizeU(float f) {
        float g = this.uMax - this.uMin;
        return (f - this.uMin) / g * 16.0F;
    }

    public float getVMin() {
        return this.vMin;
    }

    public float getVMax() {
        return this.vMax;
    }

    public float getV(double d) {
        float f = this.vMax - this.vMin;
        return this.vMin + f * (float)d / 16.0F;
    }

    public float normalizeV(float f) {
        float g = this.vMax - this.vMin;
        return (f - this.vMin) / g * 16.0F;
    }

    public Identifier getName() {
        return this.name;
    }

    public void tick() {
        this.frameTicks++;
        if (this.frameTicks >= this.animation.getFrameTime(this.activeFrame)) {
            int i = this.animation.getFrameIndex(this.activeFrame);
            int j = this.animation.getFrameCount() == 0 ? this.getFrameCount() : this.animation.getFrameCount();
            this.activeFrame = (this.activeFrame + 1) % j;
            this.frameTicks = 0;
            int k = this.animation.getFrameIndex(this.activeFrame);
            if (i != k && k >= 0 && k < this.getFrameCount()) {
                this.expandFrames(k);
            }
        } else if (this.animation.isInterpolated()) {
            this.animatePrismarine();
        }
    }

    private void animatePrismarine() {
        double d = 1.0 - (double)this.frameTicks / this.animation.getFrameTime(this.activeFrame);
        int i = this.animation.getFrameIndex(this.activeFrame);
        int j = this.animation.getFrameCount() == 0 ? this.getFrameCount() : this.animation.getFrameCount();
        int k = this.animation.getFrameIndex((this.activeFrame + 1) % j);
        if (i != k && k >= 0 && k < this.getFrameCount()) {
            if (this.activeImage == null || this.activeImage.length != this.mainImage.length) {
                if (this.activeImage != null) {
                    for (NativeImage nativeImage : this.activeImage) {
                        if (nativeImage != null) {
                            nativeImage.close();
                        }
                    }
                }

                this.activeImage = new NativeImage[this.mainImage.length];
            }

            for (int l = 0; l < this.mainImage.length; l++) {
                int m = this.width >> l;
                int n = this.height >> l;
                if (this.activeImage[l] == null) {
                    this.activeImage[l] = new NativeImage(m, n, false);
                }

                for (int o = 0; o < n; o++) {
                    for (int p = 0; p < m; p++) {
                        int q = this.getPixel(i, l, p, o);
                        int r = this.getPixel(k, l, p, o);
                        int s = this.m_66042313(d, q >> 16 & 0xFF, r >> 16 & 0xFF);
                        int t = this.m_66042313(d, q >> 8 & 0xFF, r >> 8 & 0xFF);
                        int u = this.m_66042313(d, q & 0xFF, r & 0xFF);
                        this.activeImage[l].setPixelRGBA(p, o, q & 0xFF000000 | s << 16 | t << 8 | u);
                    }
                }
            }

            this.m_56683117(0, 0, this.activeImage);
        }
    }

    private int m_66042313(double d, int i, int j) {
        return (int)(d * i + (1.0 - d) * j);
    }

    public int getFrameCount() {
        return this.framesX == null ? 0 : this.framesX.length;
    }

    public void load(Resource resource, int i) throws IOException {
        NativeImage nativeImage = NativeImage.read(resource.asStream());
        this.mainImage = new NativeImage[i];
        this.mainImage[0] = nativeImage;
        int j;
        if (this.animation != null && this.animation.getFrameWidth() != -1) {
            j = nativeImage.getWidth() / this.animation.getFrameWidth();
        } else {
            j = nativeImage.getWidth() / this.width;
        }

        int l;
        if (this.animation != null && this.animation.getFrameHeight() != -1) {
            l = nativeImage.getHeight() / this.animation.getFrameHeight();
        } else {
            l = nativeImage.getHeight() / this.height;
        }

        if (this.animation != null && this.animation.getFrameCount() > 0) {
            int n = this.animation.getUniqueFrameIndices().stream().max(Integer::compareTo).get() + 1;
            this.framesX = new int[n];
            this.framesY = new int[n];
            Arrays.fill(this.framesX, -1);
            Arrays.fill(this.framesY, -1);

            for (int o : this.animation.getUniqueFrameIndices()) {
                if (o >= j * l) {
                    throw new RuntimeException("invalid frameindex " + o);
                }

                int p = o / j;
                int q = o % j;
                this.framesX[o] = q;
                this.framesY[o] = p;
            }
        } else {
            List<AnimationFrame> list = Lists.newArrayList();
            int r = j * l;
            this.framesX = new int[r];
            this.framesY = new int[r];

            for (int s = 0; s < l; s++) {
                for (int t = 0; t < j; t++) {
                    int u = s * j + t;
                    this.framesX[u] = t;
                    this.framesY[u] = s;
                    list.add(new AnimationFrame(u, -1));
                }
            }

            int v = 1;
            boolean bl = false;
            if (this.animation != null) {
                v = this.animation.getDefaultFrameTime();
                bl = this.animation.isInterpolated();
            }

            this.animation = new AnimationMetadata(list, this.width, this.height, v, bl);
        }
    }

    public void applyMipmaps(int i) {
        try {
            this.m_02433110(i);
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, "Generating mipmaps for frame");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Frame being iterated");
            crashReportCategory.add("Frame sizes", () -> {
                StringBuilder stringBuilder = new StringBuilder();

                for (NativeImage nativeImage : this.mainImage) {
                    if (stringBuilder.length() > 0) {
                        stringBuilder.append(", ");
                    }

                    stringBuilder.append(nativeImage == null ? "null" : nativeImage.getWidth() + "x" + nativeImage.getHeight());
                }

                return stringBuilder.toString();
            });
            throw new CrashException(crashReport);
        }
    }

    public void clear() {
        if (this.mainImage != null) {
            for (NativeImage nativeImage : this.mainImage) {
                if (nativeImage != null) {
                    nativeImage.close();
                }
            }
        }

        this.mainImage = null;
        if (this.activeImage != null) {
            for (NativeImage nativeImage2 : this.activeImage) {
                if (nativeImage2 != null) {
                    nativeImage2.close();
                }
            }
        }

        this.activeImage = null;
    }

    public boolean isAnimated() {
        return this.animation != null && this.animation.getFrameCount() > 1;
    }

    @Override
    public String toString() {
        int i = this.framesX == null ? 0 : this.framesX.length;
        return "TextureAtlasSprite{name='"
            + this.name
            + '\''
            + ", frameCount="
            + i
            + ", x="
            + this.x
            + ", y="
            + this.y
            + ", height="
            + this.height
            + ", width="
            + this.width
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

    private int getPixel(int i, int j, int k, int l) {
        return this.mainImage[j].getPixelRGBA(k + (this.framesX[i] * this.width >> j), l + (this.framesY[i] * this.height >> j));
    }

    public boolean isTransparent(int i, int j, int k) {
        return (this.mainImage[0].getPixelRGBA(j + this.framesX[i] * this.width, k + this.framesY[i] * this.height) >> 24 & 0xFF) == 0;
    }

    public void clearFrames() {
        this.expandFrames(0);
    }
}

