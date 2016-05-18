package net.minecraft.client.render.texture;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.Buffer;
import java.nio.IntBuffer;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.resource.Identifier;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class TextureUtil {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final IntBuffer BUFFER = MemoryTracker.createIntBuffer(4194304);
    public static final DynamicTexture MISSING_TEXTURE = new DynamicTexture(16, 16);
    public static final int[] MISSING_DATA = MISSING_TEXTURE.getPixels();
    private static final float[] f_86245785;
    private static final int[] MIPMAP_BUFFER;

    private static float m_24609868(int i) {
        return f_86245785[i & 0xFF];
    }

    public static int genTextures() {
        return GlStateManager.genTextures();
    }

    public static void deleteTextures(int i) {
        GlStateManager.deleteTextures(i);
    }

    public static int uploadTexture(int i, BufferedImage bufferedImage) {
        return upload(i, bufferedImage, false, false);
    }

    public static void uploadTexture(int i, int[] is, int j, int k) {
        bind(i);
        upload(0, is, j, k, 0, 0, false, false, false);
    }

    public static int[][] generateMipmaps(int i, int j, int[][] is) {
        int[][] js = new int[i + 1][];
        js[0] = is[0];
        if (i > 0) {
            boolean bl = false;

            for (int k = 0; k < is.length; k++) {
                if (is[0][k] >> 24 == 0) {
                    bl = true;
                    break;
                }
            }

            for (int l = 1; l <= i; l++) {
                if (is[l] != null) {
                    js[l] = is[l];
                } else {
                    int[] ks = js[l - 1];
                    int[] ls = new int[ks.length >> 2];
                    int m = j >> l;
                    int n = ls.length / m;
                    int o = m << 1;

                    for (int p = 0; p < m; p++) {
                        for (int q = 0; q < n; q++) {
                            int r = 2 * (p + q * o);
                            ls[p + q * m] = blendPixels(ks[r + 0], ks[r + 1], ks[r + 0 + o], ks[r + 1 + o], bl);
                        }
                    }

                    js[l] = ls;
                }
            }
        }

        return js;
    }

    private static int blendPixels(int i, int j, int k, int l, boolean bl) {
        if (bl) {
            MIPMAP_BUFFER[0] = i;
            MIPMAP_BUFFER[1] = j;
            MIPMAP_BUFFER[2] = k;
            MIPMAP_BUFFER[3] = l;
            float f = 0.0F;
            float g = 0.0F;
            float h = 0.0F;
            float m = 0.0F;

            for (int n = 0; n < 4; n++) {
                if (MIPMAP_BUFFER[n] >> 24 != 0) {
                    f += m_24609868(MIPMAP_BUFFER[n] >> 24);
                    g += m_24609868(MIPMAP_BUFFER[n] >> 16);
                    h += m_24609868(MIPMAP_BUFFER[n] >> 8);
                    m += m_24609868(MIPMAP_BUFFER[n] >> 0);
                }
            }

            f /= 4.0F;
            g /= 4.0F;
            h /= 4.0F;
            m /= 4.0F;
            int o = (int)(Math.pow(f, 0.45454545454545453) * 255.0);
            int p = (int)(Math.pow(g, 0.45454545454545453) * 255.0);
            int q = (int)(Math.pow(h, 0.45454545454545453) * 255.0);
            int r = (int)(Math.pow(m, 0.45454545454545453) * 255.0);
            if (o < 96) {
                o = 0;
            }

            return o << 24 | p << 16 | q << 8 | r;
        } else {
            int s = blendPixelComponents(i, j, k, l, 24);
            int t = blendPixelComponents(i, j, k, l, 16);
            int u = blendPixelComponents(i, j, k, l, 8);
            int v = blendPixelComponents(i, j, k, l, 0);
            return s << 24 | t << 16 | u << 8 | v;
        }
    }

    private static int blendPixelComponents(int i, int j, int k, int l, int m) {
        float f = m_24609868(i >> m);
        float g = m_24609868(j >> m);
        float h = m_24609868(k >> m);
        float n = m_24609868(l >> m);
        float o = (float)((float)Math.pow((f + g + h + n) * 0.25, 0.45454545454545453));
        return (int)(o * 255.0);
    }

    public static void upload(int[][] is, int i, int j, int k, int l, boolean bl, boolean bl2) {
        for (int m = 0; m < is.length; m++) {
            int[] js = is[m];
            upload(m, js, i >> m, j >> m, k >> m, l >> m, bl, bl2, is.length > 1);
        }
    }

    private static void upload(int i, int[] is, int j, int k, int l, int m, boolean bl, boolean bl2, boolean bl3) {
        int n = 4194304 / j;
        setTextureFilter(bl, bl3);
        setTextureClamp(bl2);
        int o = 0;

        while (o < j * k) {
            int p = o / j;
            int q = Math.min(n, k - p);
            int r = j * q;
            putInBufferAt(is, o, r);
            GlStateManager.texSubImage2D(3553, i, l, m + p, j, q, 32993, 33639, BUFFER);
            o += j * q;
        }
    }

    public static int upload(int i, BufferedImage bufferedImage, boolean bl, boolean bl2) {
        prepare(i, bufferedImage.getWidth(), bufferedImage.getHeight());
        return upload(i, bufferedImage, 0, 0, bl, bl2);
    }

    public static void prepare(int i, int j, int k) {
        prepare(i, 0, j, k);
    }

    public static void prepare(int i, int j, int k, int l) {
        deleteTextures(i);
        bind(i);
        if (j >= 0) {
            GlStateManager.texParameter(3553, 33085, j);
            GlStateManager.texParameter(3553, 33082, 0);
            GlStateManager.texParameter(3553, 33083, j);
            GlStateManager.texParameter(3553, 34049, 0.0F);
        }

        for (int m = 0; m <= j; m++) {
            GlStateManager.texImage2D(3553, m, 6408, k >> m, l >> m, 0, 32993, 33639, null);
        }
    }

    public static int upload(int i, BufferedImage bufferedImage, int j, int k, boolean bl, boolean bl2) {
        bind(i);
        upload(bufferedImage, j, k, bl, bl2);
        return i;
    }

    private static void upload(BufferedImage bufferedImage, int i, int j, boolean bl, boolean bl2) {
        int k = bufferedImage.getWidth();
        int l = bufferedImage.getHeight();
        int m = 4194304 / k;
        int[] is = new int[m * k];
        setFilterWithBlur(bl);
        setTextureClamp(bl2);

        for (int n = 0; n < k * l; n += k * m) {
            int o = n / k;
            int p = Math.min(m, l - o);
            int q = k * p;
            bufferedImage.getRGB(0, o, k, p, is, 0, k);
            putInBuffer(is, q);
            GlStateManager.texSubImage2D(3553, 0, i, j + o, k, p, 32993, 33639, BUFFER);
        }
    }

    private static void setTextureClamp(boolean bl) {
        if (bl) {
            GlStateManager.texParameter(3553, 10242, 10496);
            GlStateManager.texParameter(3553, 10243, 10496);
        } else {
            GlStateManager.texParameter(3553, 10242, 10497);
            GlStateManager.texParameter(3553, 10243, 10497);
        }
    }

    private static void setFilterWithBlur(boolean bl) {
        setTextureFilter(bl, false);
    }

    private static void setTextureFilter(boolean bl, boolean bl2) {
        if (bl) {
            GlStateManager.texParameter(3553, 10241, bl2 ? 9987 : 9729);
            GlStateManager.texParameter(3553, 10240, 9729);
        } else {
            GlStateManager.texParameter(3553, 10241, bl2 ? 9986 : 9728);
            GlStateManager.texParameter(3553, 10240, 9728);
        }
    }

    private static void putInBuffer(int[] is, int i) {
        putInBufferAt(is, 0, i);
    }

    private static void putInBufferAt(int[] is, int i, int j) {
        int[] js = is;
        if (Minecraft.getInstance().options.anaglyph) {
            js = getAnaglyphColors(is);
        }

        ((Buffer)BUFFER).clear();
        BUFFER.put(js, i, j);
        ((Buffer)BUFFER).position(0).limit(j);
    }

    static void bind(int i) {
        GlStateManager.bindTexture(i);
    }

    public static int[] getPixels(ResourceManager resourceManager, Identifier identifier) throws IOException {
        Resource resource = null;

        try {
            resource = resourceManager.getResource(identifier);
            BufferedImage bufferedImage = readImage(resource.asStream());
            int i = bufferedImage.getWidth();
            int j = bufferedImage.getHeight();
            int[] is = new int[i * j];
            bufferedImage.getRGB(0, 0, i, j, is, 0, i);
            return is;
        } finally {
            IOUtils.closeQuietly(resource);
        }
    }

    public static BufferedImage readImage(InputStream inputStream) throws IOException {
        try {
            return ImageIO.read(inputStream);
        } finally {
            IOUtils.closeQuietly(inputStream);
        }
    }

    public static int[] getAnaglyphColors(int[] is) {
        int[] js = new int[is.length];

        for (int i = 0; i < is.length; i++) {
            js[i] = getAnaglyphColor(is[i]);
        }

        return js;
    }

    public static int getAnaglyphColor(int i) {
        int j = i >> 24 & 0xFF;
        int k = i >> 16 & 0xFF;
        int l = i >> 8 & 0xFF;
        int m = i & 0xFF;
        int n = (k * 30 + l * 59 + m * 11) / 100;
        int o = (k * 30 + l * 70) / 100;
        int p = (k * 30 + m * 70) / 100;
        return j << 24 | n << 16 | o << 8 | p;
    }

    public static void copyTextureValues(int[] is, int i, int j) {
        int[] js = new int[i];
        int k = j / 2;

        for (int l = 0; l < k; l++) {
            System.arraycopy(is, l * i, js, 0, i);
            System.arraycopy(is, (j - 1 - l) * i, is, l * i, i);
            System.arraycopy(js, 0, is, (j - 1 - l) * i, i);
        }
    }

    static {
        int i = -16777216;
        int j = -524040;
        int[] is = new int[]{-524040, -524040, -524040, -524040, -524040, -524040, -524040, -524040};
        int[] js = new int[]{-16777216, -16777216, -16777216, -16777216, -16777216, -16777216, -16777216, -16777216};
        int k = is.length;

        for (int l = 0; l < 16; l++) {
            System.arraycopy(l < k ? is : js, 0, MISSING_DATA, 16 * l, k);
            System.arraycopy(l < k ? js : is, 0, MISSING_DATA, 16 * l + k, k);
        }

        MISSING_TEXTURE.upload();
        f_86245785 = new float[256];

        for (int m = 0; m < f_86245785.length; m++) {
            f_86245785[m] = (float)Math.pow(m / 255.0F, 2.2);
        }

        MIPMAP_BUFFER = new int[4];
    }
}

