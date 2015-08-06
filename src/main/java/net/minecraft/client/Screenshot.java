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

    public static Text take(File file, int i, int j, RenderTarget renderTarget) {
        return take(file, null, i, j, renderTarget);
    }

    public static Text take(File file, String string, int i, int j, RenderTarget renderTarget) {
        try {
            File file2 = new File(file, "screenshots");
            file2.mkdir();
            BufferedImage bufferedImage = take(i, j, renderTarget);
            File file3;
            if (string == null) {
                file3 = nextScreenshotFile(file2);
            } else {
                file3 = new File(file2, string);
            }

            ImageIO.write(bufferedImage, "png", file3);
            Text text = new LiteralText(file3.getName());
            text.getStyle().setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_FILE, file3.getAbsolutePath()));
            text.getStyle().setUnderlined(true);
            return new TranslatableText("screenshot.success", text);
        } catch (Exception exception) {
            LOGGER.warn("Couldn't save screenshot", exception);
            return new TranslatableText("screenshot.failure", exception.getMessage());
        }
    }

    public static BufferedImage take(int i, int j, RenderTarget renderTarget) {
        if (GLX.useFbo()) {
            i = renderTarget.width;
            j = renderTarget.height;
        }

        int k = i * j;
        if (pixels == null || pixels.capacity() < k) {
            pixels = BufferUtils.createIntBuffer(k);
            pixelBuffer = new int[k];
        }

        GL11.glPixelStorei(3333, 1);
        GL11.glPixelStorei(3317, 1);
        ((Buffer)pixels).clear();
        if (GLX.useFbo()) {
            GlStateManager.bindTexture(renderTarget.colorTextureId);
            GL11.glGetTexImage(3553, 0, 32993, 33639, pixels);
        } else {
            GL11.glReadPixels(0, 0, i, j, 32993, 33639, pixels);
        }

        pixels.get(pixelBuffer);
        TextureUtil.copyTextureValues(pixelBuffer, i, j);
        BufferedImage bufferedImage = null;
        if (GLX.useFbo()) {
            bufferedImage = new BufferedImage(renderTarget.viewWidth, renderTarget.viewHeight, 1);
            int l = renderTarget.height - renderTarget.viewHeight;

            for (int m = l; m < renderTarget.height; m++) {
                for (int n = 0; n < renderTarget.viewWidth; n++) {
                    bufferedImage.setRGB(n, m - l, pixelBuffer[m * renderTarget.width + n]);
                }
            }
        } else {
            bufferedImage = new BufferedImage(i, j, 1);
            bufferedImage.setRGB(0, 0, i, j, pixelBuffer, 0, i);
        }

        return bufferedImage;
    }

    private static File nextScreenshotFile(File file) {
        String string = DATE_FORMAT.format(new Date()).toString();
        int i = 1;

        while (true) {
            File file2 = new File(file, string + (i == 1 ? "" : "_" + i) + ".png");
            if (!file2.exists()) {
                return file2;
            }

            i++;
        }
    }
}

