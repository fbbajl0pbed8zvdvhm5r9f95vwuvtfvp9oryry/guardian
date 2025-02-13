package com.mojang.blaze3d.platform;

import com.mojang.blaze3d.DontObfuscate;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.SeekableByteChannel;
import java.nio.file.Path;
import java.util.function.IntUnaryOperator;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
@DontObfuscate
public class TextureUtil {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final int MIN_MIPMAP_LEVEL = 0;
    private static final int DEFAULT_IMAGE_BUFFER_SIZE = 8192;

    private static void bind(int i) {
        RenderSystem.assertOnRenderThread();
        GlStateManager._bindTexture(i);
    }

    public static ByteBuffer readResource(InputStream inputStream) throws IOException {
        ReadableByteChannel readableByteChannel = Channels.newChannel(inputStream);
        return readableByteChannel instanceof SeekableByteChannel seekableByteChannel
            ? readResource(readableByteChannel, (int)seekableByteChannel.size() + 1)
            : readResource(readableByteChannel, 8192);
    }

    private static ByteBuffer readResource(ReadableByteChannel readableByteChannel, int i) throws IOException {
        ByteBuffer byteBuffer = MemoryUtil.memAlloc(i);

        try {
            while (readableByteChannel.read(byteBuffer) != -1) {
                if (!byteBuffer.hasRemaining()) {
                    byteBuffer = MemoryUtil.memRealloc(byteBuffer, byteBuffer.capacity() * 2);
                }
            }

            return byteBuffer;
        } catch (IOException iOException) {
            MemoryUtil.memFree(byteBuffer);
            throw iOException;
        }
    }

    public static void writeAsPNG(Path path, String string, int i, int j, int k, int l) {
        writeAsPNG(path, string, i, j, k, l, null);
    }

    public static void writeAsPNG(Path path, String string, int i, int j, int k, int l, @Nullable IntUnaryOperator intUnaryOperator) {
        RenderSystem.assertOnRenderThread();
        bind(i);

        for (int m = 0; m <= j; m++) {
            int n = k >> m;
            int o = l >> m;

            try (NativeImage nativeImage = new NativeImage(n, o, false)) {
                nativeImage.downloadTexture(m, false);
                if (intUnaryOperator != null) {
                    nativeImage.applyToAllPixels(intUnaryOperator);
                }

                Path path2 = path.resolve(string + "_" + m + ".png");
                nativeImage.writeToFile(path2);
                LOGGER.debug("Exported png to: {}", path2.toAbsolutePath());
            } catch (IOException iOException) {
                LOGGER.debug("Unable to write: ", iOException);
            }
        }
    }

    public static Path getDebugTexturePath(Path path) {
        return path.resolve("screenshots").resolve("debug");
    }

    public static Path getDebugTexturePath() {
        return getDebugTexturePath(Path.of("."));
    }
}

