package net.minecraft.client;

import java.io.File;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.pipeline.RenderTarget;
import net.minecraft.client.render.platform.NativeImage;
import net.minecraft.client.renderer.system.GLX;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.resource.SimpleResource;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class Screenshot {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final DateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss");

    public static void take(File file, int i, int j, RenderTarget renderTarget, Consumer<Text> consumer) {
        take(file, null, i, j, renderTarget, consumer);
    }

    public static void take(File file, @Nullable String string, int i, int j, RenderTarget renderTarget, Consumer<Text> consumer) {
        NativeImage nativeImage = take(i, j, renderTarget);
        File file2 = new File(file, "screenshots");
        file2.mkdir();
        File file3;
        if (string == null) {
            file3 = nextScreenshotFile(file2);
        } else {
            file3 = new File(file2, string);
        }

        SimpleResource.RESOURCE_IO
            .execute(
                () -> {
                    try {
                        nativeImage.write(file3);
                        Text text = new LiteralText(file3.getName())
                            .setFormatting(Formatting.UNDERLINE)
                            .withStyle(style -> style.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_FILE, file3.getAbsolutePath())));
                        consumer.accept(new TranslatableText("screenshot.success", text));
                    } catch (Exception exception) {
                        LOGGER.warn("Couldn't save screenshot", exception);
                        consumer.accept(new TranslatableText("screenshot.failure", exception.getMessage()));
                    } finally {
                        nativeImage.close();
                    }
                }
            );
    }

    public static NativeImage take(int i, int j, RenderTarget renderTarget) {
        if (GLX.isUsingFBOs()) {
            i = renderTarget.width;
            j = renderTarget.height;
        }

        NativeImage nativeImage = new NativeImage(i, j, false);
        if (GLX.isUsingFBOs()) {
            GlStateManager.bindTexture(renderTarget.colorTextureId);
            nativeImage.downloadTexture(0, true);
        } else {
            nativeImage.downloadFrameBuffer(true);
        }

        nativeImage.flipY();
        return nativeImage;
    }

    private static File nextScreenshotFile(File file) {
        String string = DATE_FORMAT.format(new Date());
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

