package com.mojang.blaze3d.platform;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.SeekableByteChannel;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntUnaryOperator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.GlBufferTarget;
import net.minecraft.client.gl.GlUsage;
import net.minecraft.client.gl.GpuBuffer;
import net.minecraft.client.render.RenderResourceManager;
import net.minecraft.client.texture.DrawableTexture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.util.annotation.DeobfuscateClass;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
@DeobfuscateClass
public class TextureUtil {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final int MIN_MIPMAP_LEVEL = 0;
    private static final int DEFAULT_IMAGE_BUFFER_SIZE = 8192;

    public static ByteBuffer readResource(InputStream inputStream) throws IOException {
        ReadableByteChannel readableByteChannel = Channels.newChannel(inputStream);
        return readableByteChannel instanceof SeekableByteChannel seekableByteChannel
            ? readResource(readableByteChannel, (int)seekableByteChannel.size() + 1)
            : readResource(readableByteChannel, 8192);
    }

    private static ByteBuffer readResource(ReadableByteChannel channel, int bufSize) throws IOException {
        ByteBuffer byteBuffer = MemoryUtil.memAlloc(bufSize);

        try {
            while (channel.read(byteBuffer) != -1) {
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

    public static void writeAsPNG(Path directory, String prefix, DrawableTexture texture, int scales, IntUnaryOperator colorFunction) {
        RenderSystem.assertOnRenderThread();
        int i = 0;

        for (int j = 0; j <= scales; j++) {
            i += texture.getType().getPixelSize() * texture.getMippedWidth(j) * texture.getMippedHeight(j);
        }

        GpuBuffer gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "Texture output buffer", GlBufferTarget.PIXEL_PACK, GlUsage.STATIC_READ, i);
        RenderResourceManager renderResourceManager = RenderSystem.getDevice().getResourceManager();
        Runnable runnable = () -> {
            try (GpuBuffer.ReadResult readResult = renderResourceManager.readBufferFully(gpuBuffer)) {
                int j = 0;

                for (int kx = 0; kx <= scales; kx++) {
                    int lx = texture.getMippedWidth(kx);
                    int m = texture.getMippedHeight(kx);

                    try (NativeImage nativeImage = new NativeImage(lx, m, false)) {
                        for (int n = 0; n < m; n++) {
                            for (int o = 0; o < lx; o++) {
                                int p = readResult.getBuf().getInt(j + (o + n * lx) * texture.getType().getPixelSize());
                                nativeImage.setColor(o, n, colorFunction.applyAsInt(p));
                            }
                        }

                        Path path2 = directory.resolve(prefix + "_" + kx + ".png");
                        nativeImage.writeTo(path2);
                        LOGGER.debug("Exported png to: {}", path2.toAbsolutePath());
                    } catch (IOException iOException) {
                        LOGGER.debug("Unable to write: ", iOException);
                    }

                    j += texture.getType().getPixelSize() * lx * m;
                }
            }

            gpuBuffer.close();
        };
        AtomicInteger atomicInteger = new AtomicInteger();
        int k = 0;

        for (int l = 0; l <= scales; l++) {
            renderResourceManager.setImageBufferFull(texture, gpuBuffer, k, () -> {
                if (atomicInteger.getAndIncrement() == scales) {
                    runnable.run();
                }
            }, l);
            k += texture.getType().getPixelSize() * texture.getMippedWidth(l) * texture.getMippedHeight(l);
        }
    }

    public static Path getDebugTexturePath(Path path) {
        return path.resolve("screenshots").resolve("debug");
    }

    public static Path getDebugTexturePath() {
        return getDebugTexturePath(Path.of("."));
    }
}

