package net.minecraft.client;

import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.Buffer;
import java.nio.IntBuffer;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.pipeline.RenderTarget;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureUtil;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.ClickEvent__Action;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class Screenshot {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final DateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss");
    private static IntBuffer pixels;
    private static int[] pixelBuffer;

    public static Text take(File var0, int var1, int var2, RenderTarget var3) {
        return take(var0, null, var1, var2, var3);
    }

    public static Text take(File var0, String var1, int var2, int var3, RenderTarget var4) {
        try {
            File var5 = new File(var0, "screenshots");
            var5.mkdir();
            if (GLX.useFbo()) {
                var2 = var4.width;
                var3 = var4.height;
            }

            int var6 = var2 * var3;
            if (pixels == null || pixels.capacity() < var6) {
                pixels = BufferUtils.createIntBuffer(var6);
                pixelBuffer = new int[var6];
            }

            GL11.glPixelStorei(3333, 1);
            GL11.glPixelStorei(3317, 1);
            ((Buffer)pixels).clear();
            if (GLX.useFbo()) {
                GlStateManager.bindTexture(var4.colorTextureId);
                GL11.glGetTexImage(3553, 0, 32993, 33639, pixels);
            } else {
                GL11.glReadPixels(0, 0, var2, var3, 32993, 33639, pixels);
            }

            pixels.get(pixelBuffer);
            TextureUtil.copyTextureValues(pixelBuffer, var2, var3);
            BufferedImage var7 = null;
            if (GLX.useFbo()) {
                var7 = new BufferedImage(var4.viewWidth, var4.viewHeight, 1);
                int var8 = var4.height - var4.viewHeight;

                for (int var9 = var8; var9 < var4.height; var9++) {
                    for (int var10 = 0; var10 < var4.viewWidth; var10++) {
                        var7.setRGB(var10, var9 - var8, pixelBuffer[var9 * var4.width + var10]);
                    }
                }
            } else {
                var7 = new BufferedImage(var2, var3, 1);
                var7.setRGB(0, 0, var2, var3, pixelBuffer, 0, var2);
            }

            File var13;
            if (var1 == null) {
                var13 = nextScreenshotFile(var5);
            } else {
                var13 = new File(var5, var1);
            }

            ImageIO.write(var7, "png", var13);
            LiteralText var14 = new LiteralText(var13.getName());
            var14.getStyle().setClickEvent(new ClickEvent(ClickEvent__Action.OPEN_FILE, var13.getAbsolutePath()));
            var14.getStyle().setUnderlined(true);
            return new TranslatableText("screenshot.success", var14);
        } catch (Exception var11) {
            LOGGER.warn("Couldn't save screenshot", var11);
            return new TranslatableText("screenshot.failure", var11.getMessage());
        }
    }

    private static File nextScreenshotFile(File var0) {
        String var2 = DATE_FORMAT.format(new Date()).toString();
        int var3 = 1;

        while (true) {
            File var1 = new File(var0, var2 + (var3 == 1 ? "" : "_" + var3) + ".png");
            if (!var1.exists()) {
                return var1;
            }

            var3++;
        }
    }
}

