package net.minecraft.client.util;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.io.File;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.GlBufferTarget;
import net.minecraft.client.gl.GlUsage;
import net.minecraft.client.gl.GpuBuffer;
import net.minecraft.client.render.RenderResourceManager;
import net.minecraft.client.texture.DrawableTexture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Util;
import org.slf4j.Logger;

/**
 * A screenshot recorder takes screenshots and saves them into tga file format. It also
 * holds a few utility methods for other types of screenshots.
 */
@Environment(EnvType.CLIENT)
public class ScreenshotRecorder {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final String SCREENSHOTS_DIRECTORY = "screenshots";

    public static void saveScreenshot(File gameDirectory, Framebuffer framebuffer, Consumer<Text> messageReceiver) {
        saveScreenshot(gameDirectory, null, framebuffer, messageReceiver);
    }

    public static void saveScreenshot(File gameDirectory, @Nullable String fileName, Framebuffer framebuffer, Consumer<Text> messageReceiver) {
        takeScreenshot(
            framebuffer,
            nativeImage -> {
                File file2 = new File(gameDirectory, "screenshots");
                file2.mkdir();
                File file3;
                if (fileName == null) {
                    file3 = getScreenshotFilename(file2);
                } else {
                    file3 = new File(file2, fileName);
                }

                Util.getIoWorkerExecutor()
                    .execute(
                        () -> {
                            try (nativeImage) {
                                nativeImage.writeTo(file3);
                                Text text = Text.literal(file3.getName())
                                    .formatted(Formatting.UNDERLINE)
                                    .styled(style -> style.withClickEvent(new ClickEvent.OpenFile(file3.getAbsoluteFile())));
                                messageReceiver.accept(Text.translatable("screenshot.success", text));
                            } catch (Exception exception) {
                                LOGGER.warn("Couldn't save screenshot", exception);
                                messageReceiver.accept(Text.translatable("screenshot.failure", exception.getMessage()));
                            }
                        }
                    );
            }
        );
    }

    public static void takeScreenshot(Framebuffer framebuffer, Consumer<NativeImage> consumer) {
        int i = framebuffer.textureWidth;
        int j = framebuffer.textureHeight;
        DrawableTexture drawableTexture = framebuffer.getColorAttachment();
        if (drawableTexture == null) {
            throw new IllegalStateException("Tried to capture screenshot of an incomplete framebuffer");
        }

        GpuBuffer gpuBuffer = RenderSystem.getDevice()
            .createBuffer(() -> "Screenshot buffer", GlBufferTarget.PIXEL_PACK, GlUsage.STATIC_READ, i * j * drawableTexture.getType().getPixelSize());
        RenderResourceManager renderResourceManager = RenderSystem.getDevice().getResourceManager();
        RenderSystem.getDevice().getResourceManager().setImageBufferFull(drawableTexture, gpuBuffer, 0, () -> {
            try (GpuBuffer.ReadResult readResult = renderResourceManager.readBufferFully(gpuBuffer)) {
                NativeImage nativeImage = new NativeImage(i, j, false);

                for (int k = 0; k < j; k++) {
                    for (int l = 0; l < i; l++) {
                        int m = readResult.getBuf().getInt((l + k * i) * drawableTexture.getType().getPixelSize());
                        nativeImage.setColor(l, j - k - 1, m | 0xFF000000);
                    }
                }

                consumer.accept(nativeImage);
            }

            gpuBuffer.close();
        }, 0);
    }

    private static File getScreenshotFilename(File directory) {
        String string = Util.getFormattedCurrentTime();
        int i = 1;

        while (true) {
            File file = new File(directory, string + (i == 1 ? "" : "_" + i) + ".png");
            if (!file.exists()) {
                return file;
            }

            i++;
        }
    }
}

