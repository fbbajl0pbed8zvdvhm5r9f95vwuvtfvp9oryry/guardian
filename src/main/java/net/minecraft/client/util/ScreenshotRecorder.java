package net.minecraft.client.util;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.logging.LogUtils;
import java.io.File;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Util;
import net.minecraft.util.math.ColorHelper;
import org.jspecify.annotations.Nullable;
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
        saveScreenshot(gameDirectory, null, framebuffer, 1, messageReceiver);
    }

    public static void saveScreenshot(
        File gameDirectory, @Nullable String fileName, Framebuffer framebuffer, int downscaleFactor, Consumer<Text> messageReceiver
    ) {
        takeScreenshot(
            framebuffer,
            downscaleFactor,
            image -> {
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
                            try (image) {
                                image.writeTo(file3);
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

    public static void takeScreenshot(Framebuffer framebuffer, Consumer<NativeImage> callback) {
        takeScreenshot(framebuffer, 1, callback);
    }

    public static void takeScreenshot(Framebuffer framebuffer, int downscaleFactor, Consumer<NativeImage> callback) {
        int i = framebuffer.textureWidth;
        int j = framebuffer.textureHeight;
        GpuTexture gpuTexture = framebuffer.getColorAttachment();
        if (gpuTexture == null) {
            throw new IllegalStateException("Tried to capture screenshot of an incomplete framebuffer");
        }

        if (i % downscaleFactor == 0 && j % downscaleFactor == 0) {
            GpuBuffer gpuBuffer = RenderSystem.getDevice()
                .createBuffer(() -> "Screenshot buffer", GpuBuffer.USAGE_MAP_READ | GpuBuffer.USAGE_COPY_DST, i * j * gpuTexture.getFormat().pixelSize());
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
            RenderSystem.getDevice()
                .createCommandEncoder()
                .copyTextureToBuffer(
                    gpuTexture,
                    gpuBuffer,
                    0,
                    () -> {
                        try (GpuBuffer.MappedView mappedView = commandEncoder.mapBuffer(gpuBuffer, true, false)) {
                            int l = j / downscaleFactor;
                            int m = i / downscaleFactor;
                            NativeImage nativeImage = new NativeImage(m, l, false);

                            for (int n = 0; n < l; n++) {
                                for (int o = 0; o < m; o++) {
                                    if (downscaleFactor == 1) {
                                        int p = mappedView.data().getInt((o + n * i) * gpuTexture.getFormat().pixelSize());
                                        nativeImage.setColor(o, j - n - 1, p | 0xFF000000);
                                    } else {
                                        int q = 0;
                                        int r = 0;
                                        int s = 0;

                                        for (int t = 0; t < downscaleFactor; t++) {
                                            for (int u = 0; u < downscaleFactor; u++) {
                                                int v = mappedView.data()
                                                    .getInt((o * downscaleFactor + t + (n * downscaleFactor + u) * i) * gpuTexture.getFormat().pixelSize());
                                                q += ColorHelper.getRed(v);
                                                r += ColorHelper.getGreen(v);
                                                s += ColorHelper.getBlue(v);
                                            }
                                        }

                                        int w = downscaleFactor * downscaleFactor;
                                        nativeImage.setColor(o, l - n - 1, ColorHelper.getArgb(255, q / w, r / w, s / w));
                                    }
                                }
                            }

                            callback.accept(nativeImage);
                        }

                        gpuBuffer.close();
                    },
                    0
                );
        } else {
            throw new IllegalArgumentException("Image size is not divisible by downscale factor");
        }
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

