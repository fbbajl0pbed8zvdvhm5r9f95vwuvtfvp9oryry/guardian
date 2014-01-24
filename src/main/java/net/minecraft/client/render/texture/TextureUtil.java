package net.minecraft.client.render.texture;

import java.awt.image.BufferedImage;
import java.nio.Buffer;
import java.nio.IntBuffer;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.manager.ResourceManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class TextureUtil {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final IntBuffer BUFFER = MemoryTracker.createIntBuffer(4194304);
    public static final DynamicTexture MISSING_TEXTURE = new DynamicTexture(16, 16);
    public static final int[] MISSING_DATA = MISSING_TEXTURE.getPixels();
    private static int textureMinFilter = -1;
    private static int textureMagFilter = -1;
    private static float f_02513427 = -1.0F;
    private static final int[] MIPMAP_BUFFER;

    public static int genTextures() {
        return GL11.glGenTextures();
    }

    public static void deleteTextures(int var0) {
        GL11.glDeleteTextures(var0);
    }

    public static int uploadTexture(int var0, BufferedImage var1) {
        return upload(var0, var1, false, false);
    }

    public static void uploadTexture(int var0, int[] var1, int var2, int var3) {
        bind(var0);
        upload(0, var1, var2, var3, 0, 0, false, false, false);
    }

    public static int[][] generateMipmaps(int var0, int var1, int[][] var2) {
        int[][] var3 = new int[var0 + 1][];
        var3[0] = var2[0];
        if (var0 > 0) {
            boolean var4 = false;

            for (int var5 = 0; var5 < var2.length; var5++) {
                if (var2[0][var5] >> 24 == 0) {
                    var4 = true;
                    break;
                }
            }

            for (int var14 = 1; var14 <= var0; var14++) {
                if (var2[var14] != null) {
                    var3[var14] = var2[var14];
                } else {
                    int[] var6 = var3[var14 - 1];
                    int[] var7 = new int[var6.length >> 2];
                    int var8 = var1 >> var14;
                    int var9 = var7.length / var8;
                    int var10 = var8 << 1;

                    for (int var11 = 0; var11 < var8; var11++) {
                        for (int var12 = 0; var12 < var9; var12++) {
                            int var13 = 2 * (var11 + var12 * var10);
                            var7[var11 + var12 * var8] = blendPixels(var6[var13 + 0], var6[var13 + 1], var6[var13 + 0 + var10], var6[var13 + 1 + var10], var4);
                        }
                    }

                    var3[var14] = var7;
                }
            }
        }

        return var3;
    }

    private static int blendPixels(int var0, int var1, int var2, int var3, boolean var4) {
        if (!var4) {
            int var14 = blendPixelComponents(var0, var1, var2, var3, 24);
            int var16 = blendPixelComponents(var0, var1, var2, var3, 16);
            int var18 = blendPixelComponents(var0, var1, var2, var3, 8);
            int var20 = blendPixelComponents(var0, var1, var2, var3, 0);
            return var14 << 24 | var16 << 16 | var18 << 8 | var20;
        }

        MIPMAP_BUFFER[0] = var0;
        MIPMAP_BUFFER[1] = var1;
        MIPMAP_BUFFER[2] = var2;
        MIPMAP_BUFFER[3] = var3;
        float var5 = 0.0F;
        float var6 = 0.0F;
        float var7 = 0.0F;
        float var8 = 0.0F;

        for (int var9 = 0; var9 < 4; var9++) {
            if (MIPMAP_BUFFER[var9] >> 24 != 0) {
                var5 += (float)Math.pow((MIPMAP_BUFFER[var9] >> 24 & 0xFF) / 255.0F, 2.2);
                var6 += (float)Math.pow((MIPMAP_BUFFER[var9] >> 16 & 0xFF) / 255.0F, 2.2);
                var7 += (float)Math.pow((MIPMAP_BUFFER[var9] >> 8 & 0xFF) / 255.0F, 2.2);
                var8 += (float)Math.pow((MIPMAP_BUFFER[var9] >> 0 & 0xFF) / 255.0F, 2.2);
            }
        }

        var5 /= 4.0F;
        var6 /= 4.0F;
        var7 /= 4.0F;
        var8 /= 4.0F;
        int var21 = (int)(Math.pow(var5, 0.45454545454545453) * 255.0);
        int var10 = (int)(Math.pow(var6, 0.45454545454545453) * 255.0);
        int var11 = (int)(Math.pow(var7, 0.45454545454545453) * 255.0);
        int var12 = (int)(Math.pow(var8, 0.45454545454545453) * 255.0);
        if (var21 < 96) {
            var21 = 0;
        }

        return var21 << 24 | var10 << 16 | var11 << 8 | var12;
    }

    private static int blendPixelComponents(int var0, int var1, int var2, int var3, int var4) {
        float var5 = (float)Math.pow((var0 >> var4 & 0xFF) / 255.0F, 2.2);
        float var6 = (float)Math.pow((var1 >> var4 & 0xFF) / 255.0F, 2.2);
        float var7 = (float)Math.pow((var2 >> var4 & 0xFF) / 255.0F, 2.2);
        float var8 = (float)Math.pow((var3 >> var4 & 0xFF) / 255.0F, 2.2);
        float var9 = (float)Math.pow((var5 + var6 + var7 + var8) * 0.25, 0.45454545454545453);
        return (int)(var9 * 255.0);
    }

    public static void upload(int[][] var0, int var1, int var2, int var3, int var4, boolean var5, boolean var6) {
        for (int var7 = 0; var7 < var0.length; var7++) {
            int[] var8 = var0[var7];
            upload(var7, var8, var1 >> var7, var2 >> var7, var3 >> var7, var4 >> var7, var5, var6, var0.length > 1);
        }
    }

    private static void upload(int var0, int[] var1, int var2, int var3, int var4, int var5, boolean var6, boolean var7, boolean var8) {
        int var9 = 4194304 / var2;
        setTextureFilter(var6, var8);
        setTextureClamp(var7);
        int var10 = 0;

        while (var10 < var2 * var3) {
            int var11 = var10 / var2;
            int var12 = Math.min(var9, var3 - var11);
            int var13 = var2 * var12;
            putInBufferAt(var1, var10, var13);
            GL11.glTexSubImage2D(3553, var0, var4, var5 + var11, var2, var12, 32993, 33639, BUFFER);
            var10 += var2 * var12;
        }
    }

    public static int upload(int var0, BufferedImage var1, boolean var2, boolean var3) {
        prepare(var0, var1.getWidth(), var1.getHeight());
        return upload(var0, var1, 0, 0, var2, var3);
    }

    public static void prepare(int var0, int var1, int var2) {
        prepare(var0, 0, var1, var2, 1.0F);
    }

    public static void prepare(int var0, int var1, int var2, int var3, float var4) {
        deleteTextures(var0);
        bind(var0);
        if (GLX.anisotropicFiltering) {
            GL11.glTexParameterf(3553, 34046, var4);
        }

        if (var1 > 0) {
            GL11.glTexParameteri(3553, 33085, var1);
            GL11.glTexParameterf(3553, 33082, 0.0F);
            GL11.glTexParameterf(3553, 33083, var1);
            GL11.glTexParameterf(3553, 34049, 0.0F);
        }

        for (int var5 = 0; var5 <= var1; var5++) {
            GL11.glTexImage2D(3553, var5, 6408, var2 >> var5, var3 >> var5, 0, 32993, 33639, (IntBuffer)null);
        }
    }

    public static int upload(int var0, BufferedImage var1, int var2, int var3, boolean var4, boolean var5) {
        bind(var0);
        upload(var1, var2, var3, var4, var5);
        return var0;
    }

    private static void upload(BufferedImage var0, int var1, int var2, boolean var3, boolean var4) {
        int var5 = var0.getWidth();
        int var6 = var0.getHeight();
        int var7 = 4194304 / var5;
        int[] var8 = new int[var7 * var5];
        setFilterWithBlur(var3);
        setTextureClamp(var4);

        for (int var9 = 0; var9 < var5 * var6; var9 += var5 * var7) {
            int var10 = var9 / var5;
            int var11 = Math.min(var7, var6 - var10);
            int var12 = var5 * var11;
            var0.getRGB(0, var10, var5, var11, var8, 0, var5);
            putInBuffer(var8, var12);
            GL11.glTexSubImage2D(3553, 0, var1, var2 + var10, var5, var11, 32993, 33639, BUFFER);
        }
    }

    private static void setTextureClamp(boolean var0) {
        if (var0) {
            GL11.glTexParameteri(3553, 10242, 10496);
            GL11.glTexParameteri(3553, 10243, 10496);
        } else {
            GL11.glTexParameteri(3553, 10242, 10497);
            GL11.glTexParameteri(3553, 10243, 10497);
        }
    }

    private static void setFilterWithBlur(boolean var0) {
        setTextureFilter(var0, false);
    }

    public static void m_23274534(boolean var0, boolean var1, float var2) {
        textureMinFilter = GL11.glGetTexParameteri(3553, 10241);
        textureMagFilter = GL11.glGetTexParameteri(3553, 10240);
        f_02513427 = GL11.glGetTexParameterf(3553, 34046);
        setTextureFilter(var0, var1);
        m_16032935(var2);
    }

    public static void resetTextureFilter() {
        if (textureMinFilter >= 0 && textureMagFilter >= 0 && !(f_02513427 < 0.0F)) {
            setTextureFilter(textureMinFilter, textureMagFilter);
            m_16032935(f_02513427);
            f_02513427 = -1.0F;
            textureMinFilter = -1;
            textureMagFilter = -1;
        }
    }

    private static void setTextureFilter(int var0, int var1) {
        GL11.glTexParameteri(3553, 10241, var0);
        GL11.glTexParameteri(3553, 10240, var1);
    }

    private static void m_16032935(float var0) {
        GL11.glTexParameterf(3553, 34046, var0);
    }

    private static void setTextureFilter(boolean var0, boolean var1) {
        if (var0) {
            GL11.glTexParameteri(3553, 10241, var1 ? 9987 : 9729);
            GL11.glTexParameteri(3553, 10240, 9729);
        } else {
            GL11.glTexParameteri(3553, 10241, var1 ? 9986 : 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
        }
    }

    private static void putInBuffer(int[] var0, int var1) {
        putInBufferAt(var0, 0, var1);
    }

    private static void putInBufferAt(int[] var0, int var1, int var2) {
        int[] var3 = var0;
        if (Minecraft.getInstance().options.anaglyph) {
            var3 = getAnaglyphColors(var0);
        }

        ((Buffer)BUFFER).clear();
        BUFFER.put(var3, var1, var2);
        ((Buffer)BUFFER).position(0).limit(var2);
    }

    static void bind(int var0) {
        GL11.glBindTexture(3553, var0);
    }

    public static int[] getPixels(ResourceManager var0, Identifier var1) {
        BufferedImage var2 = ImageIO.read(var0.getResource(var1).asStream());
        int var3 = var2.getWidth();
        int var4 = var2.getHeight();
        int[] var5 = new int[var3 * var4];
        var2.getRGB(0, 0, var3, var4, var5, 0, var3);
        return var5;
    }

    public static int[] getAnaglyphColors(int[] var0) {
        int[] var1 = new int[var0.length];

        for (int var2 = 0; var2 < var0.length; var2++) {
            int var3 = var0[var2] >> 24 & 0xFF;
            int var4 = var0[var2] >> 16 & 0xFF;
            int var5 = var0[var2] >> 8 & 0xFF;
            int var6 = var0[var2] & 0xFF;
            int var7 = (var4 * 30 + var5 * 59 + var6 * 11) / 100;
            int var8 = (var4 * 30 + var5 * 70) / 100;
            int var9 = (var4 * 30 + var6 * 70) / 100;
            var1[var2] = var3 << 24 | var7 << 16 | var8 << 8 | var9;
        }

        return var1;
    }

    public static int[] setTextureFrames(int[] var0, int var1, int var2, int var3) {
        int var4 = var1 + 2 * var3;

        for (int var5 = var2 - 1; var5 >= 0; var5--) {
            int var6 = var5 * var1;
            int var7 = var3 + (var5 + var3) * var4;

            for (int var8 = 0; var8 < var3; var8 += var1) {
                int var9 = Math.min(var1, var3 - var8);
                System.arraycopy(var0, var6 + var1 - var9, var0, var7 - var8 - var9, var9);
            }

            System.arraycopy(var0, var6, var0, var7, var1);

            for (int var14 = 0; var14 < var3; var14 += var1) {
                System.arraycopy(var0, var6, var0, var7 + var1 + var14, Math.min(var1, var3 - var14));
            }
        }

        for (int var10 = 0; var10 < var3; var10 += var2) {
            int var12 = Math.min(var2, var3 - var10);
            System.arraycopy(var0, (var3 + var2 - var12) * var4, var0, (var3 - var10 - var12) * var4, var4 * var12);
        }

        for (int var11 = 0; var11 < var3; var11 += var2) {
            int var13 = Math.min(var2, var3 - var11);
            System.arraycopy(var0, var3 * var4, var0, (var2 + var3 + var11) * var4, var4 * var13);
        }

        return var0;
    }

    public static void copyTextureValues(int[] var0, int var1, int var2) {
        int[] var3 = new int[var1];
        int var4 = var2 / 2;

        for (int var5 = 0; var5 < var4; var5++) {
            System.arraycopy(var0, var5 * var1, var3, 0, var1);
            System.arraycopy(var0, (var2 - 1 - var5) * var1, var0, var5 * var1, var1);
            System.arraycopy(var3, 0, var0, (var2 - 1 - var5) * var1, var1);
        }
    }

    static {
        int var0 = -16777216;
        int var1 = -524040;
        int[] var2 = new int[]{-524040, -524040, -524040, -524040, -524040, -524040, -524040, -524040};
        int[] var3 = new int[]{-16777216, -16777216, -16777216, -16777216, -16777216, -16777216, -16777216, -16777216};
        int var4 = var2.length;

        for (int var5 = 0; var5 < 16; var5++) {
            System.arraycopy(var5 < var4 ? var2 : var3, 0, MISSING_DATA, 16 * var5, var4);
            System.arraycopy(var5 < var4 ? var3 : var2, 0, MISSING_DATA, 16 * var5 + var4, var4);
        }

        MISSING_TEXTURE.upload();
        MIPMAP_BUFFER = new int[4];
    }
}

