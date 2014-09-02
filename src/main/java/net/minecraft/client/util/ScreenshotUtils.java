package net.minecraft.client.util;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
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
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.texture.TextureUtil;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.ClickEventAction;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ScreenshotUtils {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final DateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss");
    private static IntBuffer intBuffer;
    private static int[] field_1035;

    public static Text saveScreenshot(File var0, int var1, int var2, Framebuffer var3) {
        return saveScreenshot(var0, null, var1, var2, var3);
    }

    public static Text saveScreenshot(File var0, String var1, int var2, int var3, Framebuffer var4) {
        try {
            File var5 = new File(var0, "screenshots");
            var5.mkdir();
            if (GLX.supportsFbo()) {
                var2 = var4.textureWidth;
                var3 = var4.textureHeight;
            }

            int var6 = var2 * var3;
            if (intBuffer == null || intBuffer.capacity() < var6) {
                intBuffer = BufferUtils.createIntBuffer(var6);
                field_1035 = new int[var6];
            }

            GL11.glPixelStorei(3333, 1);
            GL11.glPixelStorei(3317, 1);
            ((Buffer)intBuffer).clear();
            if (GLX.supportsFbo()) {
                GlStateManager.bindTexture(var4.colorAttachment);
                GL11.glGetTexImage(3553, 0, 32993, 33639, intBuffer);
            } else {
                GL11.glReadPixels(0, 0, var2, var3, 32993, 33639, intBuffer);
            }

            intBuffer.get(field_1035);
            TextureUtil.flipXY(field_1035, var2, var3);
            BufferedImage var7 = null;
            if (GLX.supportsFbo()) {
                var7 = new BufferedImage(var4.viewportWidth, var4.viewportHeight, 1);
                int var8 = var4.textureHeight - var4.viewportHeight;

                for (int var9 = var8; var9 < var4.textureHeight; var9++) {
                    for (int var10 = 0; var10 < var4.viewportWidth; var10++) {
                        var7.setRGB(var10, var9 - var8, field_1035[var9 * var4.textureWidth + var10]);
                    }
                }
            } else {
                var7 = new BufferedImage(var2, var3, 1);
                var7.setRGB(0, 0, var2, var3, field_1035, 0, var2);
            }

            File var13;
            if (var1 == null) {
                var13 = getScreenshotFile(var5);
            } else {
                var13 = new File(var5, var1);
            }

            ImageIO.write(var7, "png", var13);
            LiteralText var14 = new LiteralText(var13.getName());
            var14.getStyle().setClickEvent(new ClickEvent(ClickEventAction.OPEN_FILE, var13.getAbsolutePath()));
            var14.getStyle().setUnderline(true);
            return new TranslatableText("screenshot.success", var14);
        } catch (Exception var11) {
            LOGGER.warn("Couldn't save screenshot", var11);
            return new TranslatableText("screenshot.failure", var11.getMessage());
        }
    }

    private static File getScreenshotFile(File var0) {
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

