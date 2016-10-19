package net.minecraft.client.render.texture;

import com.google.common.collect.Lists;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.PngInfo;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.metadata.AnimationFrame;
import net.minecraft.client.resource.metadata.AnimationMetadata;
import net.minecraft.resource.Identifier;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.crash.CrashReportDetail;

@Environment(EnvType.CLIENT)
public class TextureAtlasSprite {
    private final String name;
    protected List<int[][]> frames = Lists.newArrayList();
    protected int[][] textureImage;
    private AnimationMetadata animation;
    protected boolean rotated;
    protected int x;
    protected int y;
    protected int width;
    protected int height;
    private float uMin;
    private float uMax;
    private float vMin;
    private float vMax;
    protected int activeFrame;
    protected int frameTicks;

    protected TextureAtlasSprite(String string) {
        this.name = string;
    }

    protected static TextureAtlasSprite builtIn(Identifier identifier) {
        return new TextureAtlasSprite(identifier.toString());
    }

    public void init(int i, int j, int k, int l, boolean bl) {
        this.x = k;
        this.y = l;
        this.rotated = bl;
        float f = (float)(0.01F / i);
        float g = (float)(0.01F / j);
        this.uMin = k / (float)i + f;
        this.uMax = (k + this.width) / (float)i - f;
        this.vMin = (float)l / j + g;
        this.vMax = (float)(l + this.height) / j - g;
    }

    public void set(TextureAtlasSprite textureAtlasSprite) {
        this.x = textureAtlasSprite.x;
        this.y = textureAtlasSprite.y;
        this.width = textureAtlasSprite.width;
        this.height = textureAtlasSprite.height;
        this.rotated = textureAtlasSprite.rotated;
        this.uMin = textureAtlasSprite.uMin;
        this.uMax = textureAtlasSprite.uMax;
        this.vMin = textureAtlasSprite.vMin;
        this.vMax = textureAtlasSprite.vMax;
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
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

    public String getName() {
        return this.name;
    }

    public void tick() {
        this.frameTicks++;
        if (this.frameTicks >= this.animation.getFrameTime(this.activeFrame)) {
            int i = this.animation.getFrameIndex(this.activeFrame);
            int j = this.animation.getFrameCount() == 0 ? this.frames.size() : this.animation.getFrameCount();
            this.activeFrame = (this.activeFrame + 1) % j;
            this.frameTicks = 0;
            int k = this.animation.getFrameIndex(this.activeFrame);
            if (i != k && k >= 0 && k < this.frames.size()) {
                TextureUtil.upload(this.frames.get(k), this.width, this.height, this.x, this.y, false, false);
            }
        } else if (this.animation.isInterpolated()) {
            this.animatePrismarine();
        }
    }

    private void animatePrismarine() {
        double d = 1.0 - (double)this.frameTicks / this.animation.getFrameTime(this.activeFrame);
        int i = this.animation.getFrameIndex(this.activeFrame);
        int j = this.animation.getFrameCount() == 0 ? this.frames.size() : this.animation.getFrameCount();
        int k = this.animation.getFrameIndex((this.activeFrame + 1) % j);
        if (i != k && k >= 0 && k < this.frames.size()) {
            int[][] is = this.frames.get(i);
            int[][] js = this.frames.get(k);
            if (this.textureImage == null || this.textureImage.length != is.length) {
                this.textureImage = new int[is.length][];
            }

            for (int l = 0; l < is.length; l++) {
                if (this.textureImage[l] == null) {
                    this.textureImage[l] = new int[is[l].length];
                }

                if (l < js.length && js[l].length == is[l].length) {
                    for (int m = 0; m < is[l].length; m++) {
                        int n = is[l][m];
                        int o = js[l][m];
                        int p = this.m_66042313(d, n >> 16 & 0xFF, o >> 16 & 0xFF);
                        int q = this.m_66042313(d, n >> 8 & 0xFF, o >> 8 & 0xFF);
                        int r = this.m_66042313(d, n & 0xFF, o & 0xFF);
                        this.textureImage[l][m] = n & 0xFF000000 | p << 16 | q << 8 | r;
                    }
                }
            }

            TextureUtil.upload(this.textureImage, this.width, this.height, this.x, this.y, false, false);
        }
    }

    private int m_66042313(double d, int i, int j) {
        return (int)(d * i + (1.0 - d) * j);
    }

    public int[][] getFrame(int i) {
        return this.frames.get(i);
    }

    public int getFrameCount() {
        return this.frames.size();
    }

    public void setWidth(int i) {
        this.width = i;
    }

    public void setHeight(int i) {
        this.height = i;
    }

    public void setSize(PngInfo pngInfo, boolean bl) throws IOException {
        this.clear();
        this.width = pngInfo.width;
        this.height = pngInfo.height;
        if (bl) {
            this.height = this.width;
        } else if (pngInfo.height != pngInfo.width) {
            throw new RuntimeException("broken aspect ratio and not an animation");
        }
    }

    public void load(Resource resource, int i) throws IOException {
        BufferedImage bufferedImage = TextureUtil.readImage(resource.asStream());
        AnimationMetadata animationMetadata = resource.getMetadata("animation");
        int[][] is = new int[i][];
        is[0] = new int[bufferedImage.getWidth() * bufferedImage.getHeight()];
        bufferedImage.getRGB(0, 0, bufferedImage.getWidth(), bufferedImage.getHeight(), is[0], 0, bufferedImage.getWidth());
        if (animationMetadata == null) {
            this.frames.add(is);
        } else {
            int j = bufferedImage.getHeight() / this.width;
            if (animationMetadata.getFrameCount() > 0) {
                for (int k : animationMetadata.getUniqueFrameIndices()) {
                    if (k >= j) {
                        throw new RuntimeException("invalid frameindex " + k);
                    }

                    this.expandFrames(k);
                    this.frames.set(k, resize(is, this.width, this.width, k));
                }

                this.animation = animationMetadata;
            } else {
                List<AnimationFrame> list = Lists.newArrayList();

                for (int l = 0; l < j; l++) {
                    this.frames.add(resize(is, this.width, this.width, l));
                    list.add(new AnimationFrame(l, -1));
                }

                this.animation = new AnimationMetadata(
                    list, this.width, this.height, animationMetadata.getDefaultFrameTime(), animationMetadata.isInterpolated()
                );
            }
        }
    }

    public void applyMipmaps(int i) {
        List<int[][]> list = Lists.newArrayList();

        for (int j = 0; j < this.frames.size(); j++) {
            final int[][] is = this.frames.get(j);
            if (is != null) {
                try {
                    list.add(TextureUtil.generateMipmaps(i, this.width, is));
                } catch (Throwable throwable) {
                    CrashReport crashReport = CrashReport.of(throwable, "Generating mipmaps for frame");
                    CrashReportCategory crashReportCategory = crashReport.addCategory("Frame being iterated");
                    crashReportCategory.add("Frame index", j);
                    crashReportCategory.add("Frame sizes", new CrashReportDetail<String>() {
                        public String call() throws Exception {
                            StringBuilder stringBuilder = new StringBuilder();

                            for (int[] isx : is) {
                                if (stringBuilder.length() > 0) {
                                    stringBuilder.append(", ");
                                }

                                stringBuilder.append(isx == null ? "null" : isx.length);
                            }

                            return stringBuilder.toString();
                        }
                    });
                    throw new CrashException(crashReport);
                }
            }
        }

        this.setFrames(list);
    }

    private void expandFrames(int i) {
        if (this.frames.size() <= i) {
            for (int j = this.frames.size(); j <= i; j++) {
                this.frames.add(null);
            }
        }
    }

    private static int[][] resize(int[][] is, int i, int j, int k) {
        int[][] js = new int[is.length][];

        for (int l = 0; l < is.length; l++) {
            int[] ks = is[l];
            if (ks != null) {
                js[l] = new int[(i >> l) * (j >> l)];
                System.arraycopy(ks, k * js[l].length, js[l], 0, js[l].length);
            }
        }

        return js;
    }

    public void clearFrames() {
        this.frames.clear();
    }

    public boolean isAnimated() {
        return this.animation != null;
    }

    public void setFrames(List<int[][]> list) {
        this.frames = list;
    }

    private void clear() {
        this.animation = null;
        this.setFrames(Lists.newArrayList());
        this.activeFrame = 0;
        this.frameTicks = 0;
    }

    @Override
    public String toString() {
        return "TextureAtlasSprite{name='"
            + this.name
            + '\''
            + ", frameCount="
            + this.frames.size()
            + ", rotated="
            + this.rotated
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
}

