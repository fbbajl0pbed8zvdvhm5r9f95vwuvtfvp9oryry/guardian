package net.minecraft.client;

import com.mojang.blaze3d.buffers.BufferType;
import com.mojang.blaze3d.buffers.BufferUsage;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.logging.LogUtils;
import java.io.File;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class Screenshot {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final String SCREENSHOT_DIR = "screenshots";

    public static void grab(File file, RenderTarget renderTarget, Consumer<Component> consumer) {
        grab(file, null, renderTarget, consumer);
    }

    public static void grab(File file, @Nullable String string, RenderTarget renderTarget, Consumer<Component> consumer) {
        takeScreenshot(
            renderTarget,
            nativeImage -> {
                File file2 = new File(file, "screenshots");
                file2.mkdir();
                File file3;
                if (string == null) {
                    file3 = getFile(file2);
                } else {
                    file3 = new File(file2, string);
                }

                Util.ioPool()
                    .execute(
                        () -> {
                            try (nativeImage) {
                                nativeImage.writeToFile(file3);
                                Component component = Component.literal(file3.getName())
                                    .withStyle(ChatFormatting.UNDERLINE)
                                    .withStyle(style -> style.withClickEvent(new ClickEvent.OpenFile(file3.getAbsoluteFile())));
                                consumer.accept(Component.translatable("screenshot.success", component));
                            } catch (Exception exception) {
                                LOGGER.warn("Couldn't save screenshot", exception);
                                consumer.accept(Component.translatable("screenshot.failure", exception.getMessage()));
                            }
                        }
                    );
            }
        );
    }

    public static void takeScreenshot(RenderTarget renderTarget, Consumer<NativeImage> consumer) {
        int i = renderTarget.width;
        int j = renderTarget.height;
        GpuTexture gpuTexture = renderTarget.getColorTexture();
        if (gpuTexture == null) {
            throw new IllegalStateException("Tried to capture screenshot of an incomplete framebuffer");
        }

        GpuBuffer gpuBuffer = RenderSystem.getDevice()
            .createBuffer(() -> "Screenshot buffer", BufferType.PIXEL_PACK, BufferUsage.STATIC_READ, i * j * gpuTexture.getFormat().pixelSize());
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        RenderSystem.getDevice().createCommandEncoder().copyTextureToBuffer(gpuTexture, gpuBuffer, 0, () -> {
            try (GpuBuffer.ReadView readView = commandEncoder.readBuffer(gpuBuffer)) {
                NativeImage nativeImage = new NativeImage(i, j, false);

                for (int k = 0; k < j; k++) {
                    for (int l = 0; l < i; l++) {
                        int m = readView.data().getInt((l + k * i) * gpuTexture.getFormat().pixelSize());
                        nativeImage.setPixelABGR(l, j - k - 1, m | 0xFF000000);
                    }
                }

                consumer.accept(nativeImage);
            }

            gpuBuffer.close();
        }, 0);
    }

    private static File getFile(File file) {
        String string = Util.getFilenameFormattedDateTime();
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

