package com.mojang.blaze3d.platform;

import com.mojang.blaze3d.DontObfuscate;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.IntArrayFIFOQueue;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.SeekableByteChannel;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntUnaryOperator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.ARGB;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
@DontObfuscate
public class TextureUtil {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final int MIN_MIPMAP_LEVEL = 0;
    private static final int DEFAULT_IMAGE_BUFFER_SIZE = 8192;
    private static final int[][] DIRECTIONS = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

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

            byteBuffer.flip();
            return byteBuffer;
        } catch (IOException iOException) {
            MemoryUtil.memFree(byteBuffer);
            throw iOException;
        }
    }

    public static void writeAsPNG(Path path, String string, GpuTexture gpuTexture, int i, IntUnaryOperator intUnaryOperator) {
        RenderSystem.assertOnRenderThread();
        int j = 0;

        for (int k = 0; k <= i; k++) {
            j += gpuTexture.getFormat().pixelSize() * gpuTexture.getWidth(k) * gpuTexture.getHeight(k);
        }

        GpuBuffer gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "Texture output buffer", 9, j);
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        Runnable runnable = () -> {
            try (GpuBuffer.MappedView mappedView = commandEncoder.mapBuffer(gpuBuffer, true, false)) {
                int jx = 0;

                for (int k = 0; k <= i; k++) {
                    int lx = gpuTexture.getWidth(k);
                    int mx = gpuTexture.getHeight(k);

                    try (NativeImage nativeImage = new NativeImage(lx, mx, false)) {
                        for (int n = 0; n < mx; n++) {
                            for (int o = 0; o < lx; o++) {
                                int p = mappedView.data().getInt(jx + (o + n * lx) * gpuTexture.getFormat().pixelSize());
                                nativeImage.setPixelABGR(o, n, intUnaryOperator.applyAsInt(p));
                            }
                        }

                        Path path2 = path.resolve(string + "_" + k + ".png");
                        nativeImage.writeToFile(path2);
                        LOGGER.debug("Exported png to: {}", path2.toAbsolutePath());
                    } catch (IOException iOException) {
                        LOGGER.debug("Unable to write: ", iOException);
                    }

                    jx += gpuTexture.getFormat().pixelSize() * lx * mx;
                }
            }

            gpuBuffer.close();
        };
        AtomicInteger atomicInteger = new AtomicInteger();
        int l = 0;

        for (int m = 0; m <= i; m++) {
            commandEncoder.copyTextureToBuffer(gpuTexture, gpuBuffer, l, () -> {
                if (atomicInteger.getAndIncrement() == i) {
                    runnable.run();
                }
            }, m);
            l += gpuTexture.getFormat().pixelSize() * gpuTexture.getWidth(m) * gpuTexture.getHeight(m);
        }
    }

    public static Path getDebugTexturePath(Path path) {
        return path.resolve("screenshots").resolve("debug");
    }

    public static Path getDebugTexturePath() {
        return getDebugTexturePath(Path.of("."));
    }

    public static void solidify(NativeImage nativeImage) {
        int i = nativeImage.getWidth();
        int j = nativeImage.getHeight();
        int[] is = new int[i * j];
        int[] js = new int[i * j];
        Arrays.fill(js, Integer.MAX_VALUE);
        IntArrayFIFOQueue intArrayFIFOQueue = new IntArrayFIFOQueue();

        for (int k = 0; k < i; k++) {
            for (int l = 0; l < j; l++) {
                int m = nativeImage.getPixel(k, l);
                if (ARGB.alpha(m) != 0) {
                    int n = pack(k, l, i);
                    js[n] = 0;
                    is[n] = m;
                    intArrayFIFOQueue.enqueue(n);
                }
            }
        }

        while (!intArrayFIFOQueue.isEmpty()) {
            int o = intArrayFIFOQueue.dequeueInt();
            int p = x(o, i);
            int q = y(o, i);

            for (int[] ks : DIRECTIONS) {
                int r = p + ks[0];
                int s = q + ks[1];
                int t = pack(r, s, i);
                if (r >= 0 && s >= 0 && r < i && s < j && js[t] > js[o] + 1) {
                    js[t] = js[o] + 1;
                    is[t] = is[o];
                    intArrayFIFOQueue.enqueue(t);
                }
            }
        }

        for (int u = 0; u < i; u++) {
            for (int v = 0; v < j; v++) {
                int w = nativeImage.getPixel(u, v);
                if (ARGB.alpha(w) == 0) {
                    nativeImage.setPixel(u, v, ARGB.color(0, is[pack(u, v, i)]));
                } else {
                    nativeImage.setPixel(u, v, w);
                }
            }
        }
    }

    private static int pack(int i, int j, int k) {
        return i + j * k;
    }

    private static int x(int i, int j) {
        return i % j;
    }

    private static int y(int i, int j) {
        return i / j;
    }
}

