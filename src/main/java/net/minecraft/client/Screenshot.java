package net.minecraft.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class Screenshot {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final DateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss");
    private int rowHeight;
    private final DataOutputStream outputStream;
    private final byte[] bytes;
    private final int width;
    private final int height;
    private File file;

    /**
     * Saves a screenshot in the game directory with a time-stamped filename.
     * Returns an ITextComponent indicating the success/failure of the saving.
     */
    public static void grab(File gameDirectory, int width, int height, RenderTarget buffer, Consumer<Component> messageConsumer) {
        grab(gameDirectory, null, width, height, buffer, messageConsumer);
    }

    /**
     * Saves a screenshot in the game directory with the given file name (or null to generate a time-stamped name).
     * Returns an ITextComponent indicating the success/failure of the saving.
     */
    public static void grab(
        File gameDirectory, @Nullable String screenshotName, int width, int height, RenderTarget buffer, Consumer<Component> messageConsumer
    ) {
        if (!RenderSystem.isOnRenderThread()) {
            RenderSystem.recordRenderCall(() -> _grab(gameDirectory, screenshotName, width, height, buffer, messageConsumer));
        } else {
            _grab(gameDirectory, screenshotName, width, height, buffer, messageConsumer);
        }
    }

    private static void _grab(
        File gameDirectory, @Nullable String screenshotName, int width, int height, RenderTarget buffer, Consumer<Component> messageConsumer
    ) {
        NativeImage nativeImage = takeScreenshot(width, height, buffer);
        File file = new File(gameDirectory, "screenshots");
        file.mkdir();
        File file2;
        if (screenshotName == null) {
            file2 = getFile(file);
        } else {
            file2 = new File(file, screenshotName);
        }

        Util.ioPool()
            .execute(
                () -> {
                    try {
                        nativeImage.writeToFile(file2);
                        Component component = new TextComponent(file2.getName())
                            .withStyle(ChatFormatting.UNDERLINE)
                            .withStyle(style -> style.withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_FILE, file2.getAbsolutePath())));
                        messageConsumer.accept(new TranslatableComponent("screenshot.success", component));
                    } catch (Exception exception) {
                        LOGGER.warn("Couldn't save screenshot", exception);
                        messageConsumer.accept(new TranslatableComponent("screenshot.failure", exception.getMessage()));
                    } finally {
                        nativeImage.close();
                    }
                }
            );
    }

    public static NativeImage takeScreenshot(int width, int height, RenderTarget framebuffer) {
        width = framebuffer.width;
        height = framebuffer.height;
        NativeImage nativeImage = new NativeImage(width, height, false);
        RenderSystem.bindTexture(framebuffer.getColorTextureId());
        nativeImage.downloadTexture(0, true);
        nativeImage.flipY();
        return nativeImage;
    }

    /**
     * Creates a unique PNG file in the given directory named by a timestamp.  Handles cases where the timestamp alone is not enough to create a uniquely named file, though it still might suffer from an unlikely race condition where the filename was unique when this method was called, but another process or thread created a file at the same path immediately after this method returned.
     */
    private static File getFile(File gameDirectory) {
        String string = DATE_FORMAT.format(new Date());
        int i = 1;

        while (true) {
            File file = new File(gameDirectory, string + (i == 1 ? "" : "_" + i) + ".png");
            if (!file.exists()) {
                return file;
            }

            i++;
        }
    }

    public Screenshot(File file, int i, int j, int k) throws IOException {
        this.width = i;
        this.height = j;
        this.rowHeight = k;
        File file2 = new File(file, "screenshots");
        file2.mkdir();
        String string = "huge_" + DATE_FORMAT.format(new Date());
        int l = 1;

        while ((this.file = new File(file2, string + (l == 1 ? "" : "_" + l) + ".tga")).exists()) {
            l++;
        }

        byte[] bs = new byte[18];
        bs[2] = 2;
        bs[12] = (byte)(i % 256);
        bs[13] = (byte)(i / 256);
        bs[14] = (byte)(j % 256);
        bs[15] = (byte)(j / 256);
        bs[16] = 24;
        this.bytes = new byte[i * k * 3];
        this.outputStream = new DataOutputStream(new FileOutputStream(this.file));
        this.outputStream.write(bs);
    }

    public void addRegion(ByteBuffer byteBuffer, int i, int j, int k, int l) {
        int m = k;
        int n = l;
        if (m > this.width - i) {
            m = this.width - i;
        }

        if (n > this.height - j) {
            n = this.height - j;
        }

        this.rowHeight = n;

        for (int o = 0; o < n; o++) {
            byteBuffer.position((l - n) * k * 3 + o * k * 3);
            int p = (i + o * this.width) * 3;
            byteBuffer.get(this.bytes, p, m * 3);
        }
    }

    public void saveRow() throws IOException {
        this.outputStream.write(this.bytes, 0, this.width * 3 * this.rowHeight);
    }

    public File close() throws IOException {
        this.outputStream.close();
        return this.file;
    }
}

