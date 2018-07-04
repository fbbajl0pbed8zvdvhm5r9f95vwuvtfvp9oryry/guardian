package net.minecraft.client.render.platform;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.channels.WritableByteChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.EnumSet;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureUtil;
import org.apache.commons.io.IOUtils;
import org.lwjgl.stb.STBIWriteCallback;
import org.lwjgl.stb.STBImage;
import org.lwjgl.stb.STBImageResize;
import org.lwjgl.stb.STBImageWrite;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public final class NativeImage implements AutoCloseable {
    private static final Set<StandardOpenOption> OPEN_OPTIONS = EnumSet.of(
        StandardOpenOption.WRITE, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING
    );
    private final int width;
    private final int height;
    private final boolean useStbFree;
    private long pixels;
    private final int size;

    public NativeImage(int i, int j, boolean bl) {
        this.width = i;
        this.height = j;
        this.size = i * j * 4;
        this.useStbFree = false;
        if (bl) {
            this.pixels = MemoryUtil.nmemCalloc(1L, this.size);
        } else {
            this.pixels = MemoryUtil.nmemAlloc(this.size);
        }
    }

    private NativeImage(int i, int j, boolean bl, long l) {
        this.width = i;
        this.height = j;
        this.useStbFree = bl;
        this.pixels = l;
        this.size = i * j * 4;
    }

    @Override
    public String toString() {
        return "NativeImage[" + this.width + "x" + this.height + "@" + this.pixels + (this.useStbFree ? "S" : "N") + "]";
    }

    public static NativeImage read(InputStream inputStream) throws IOException {
        ByteBuffer byteBuffer = null;

        try {
            byteBuffer = TextureUtil.readResource(inputStream);
            ((Buffer)byteBuffer).rewind();
            return read(byteBuffer);
        } finally {
            MemoryUtil.memFree(byteBuffer);
            IOUtils.closeQuietly(inputStream);
        }
    }

    public static NativeImage read(ByteBuffer byteBuffer) throws IOException {
        if (MemoryUtil.memAddress(byteBuffer) == 0L) {
            throw new IllegalArgumentException("Invalid buffer");
        }

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            IntBuffer intBuffer = memoryStack.mallocInt(1);
            IntBuffer intBuffer2 = memoryStack.mallocInt(1);
            IntBuffer intBuffer3 = memoryStack.mallocInt(1);
            ByteBuffer byteBuffer2 = STBImage.stbi_load_from_memory(byteBuffer, intBuffer, intBuffer2, intBuffer3, 4);
            if (byteBuffer2 == null) {
                throw new IOException("Could not load image: " + STBImage.stbi_failure_reason());
            } else {
                return new NativeImage(intBuffer.get(0), intBuffer2.get(0), true, MemoryUtil.memAddress(byteBuffer2));
            }
        }
    }

    private static void setClamp(boolean bl) {
        if (bl) {
            GlStateManager.texParameter(3553, 10242, 10496);
            GlStateManager.texParameter(3553, 10243, 10496);
        } else {
            GlStateManager.texParameter(3553, 10242, 10497);
            GlStateManager.texParameter(3553, 10243, 10497);
        }
    }

    private static void setFilter(boolean bl, boolean bl2) {
        if (bl) {
            GlStateManager.texParameter(3553, 10241, bl2 ? 9987 : 9729);
            GlStateManager.texParameter(3553, 10240, 9729);
        } else {
            GlStateManager.texParameter(3553, 10241, bl2 ? 9986 : 9728);
            GlStateManager.texParameter(3553, 10240, 9728);
        }
    }

    private void checkAllocated() {
        if (this.pixels == 0L) {
            throw new IllegalStateException("Image is not allocated.");
        }
    }

    @Override
    public void close() {
        if (this.pixels != 0L) {
            if (this.useStbFree) {
                STBImage.nstbi_image_free(this.pixels);
            } else {
                MemoryUtil.nmemFree(this.pixels);
            }
        }

        this.pixels = 0L;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public int getPixelRGBA(int i, int j) {
        if (i <= this.width && j <= this.height) {
            this.checkAllocated();
            return MemoryUtil.memIntBuffer(this.pixels, this.size).get(i + j * this.width);
        } else {
            throw new IllegalArgumentException(String.format("(%s, %s) outside of image bounds (%s, %s)", i, j, this.width, this.height));
        }
    }

    public void setPixelRGBA(int i, int j, int k) {
        if (i <= this.width && j <= this.height) {
            this.checkAllocated();
            MemoryUtil.memIntBuffer(this.pixels, this.size).put(i + j * this.width, k);
        } else {
            throw new IllegalArgumentException(String.format("(%s, %s) outside of image bounds (%s, %s)", i, j, this.width, this.height));
        }
    }

    public void blendPixel(int i, int j, int k) {
        int l = this.getPixelRGBA(i, j);
        float f = (k >> 24 & 0xFF) / 255.0F;
        float g = (k >> 16 & 0xFF) / 255.0F;
        float h = (k >> 8 & 0xFF) / 255.0F;
        float m = (k >> 0 & 0xFF) / 255.0F;
        float n = (l >> 24 & 0xFF) / 255.0F;
        float o = (l >> 16 & 0xFF) / 255.0F;
        float p = (l >> 8 & 0xFF) / 255.0F;
        float q = (l >> 0 & 0xFF) / 255.0F;
        float r = f;
        float s = 1.0F - f;
        float t = f * r + n * s;
        float u = g * r + o * s;
        float v = h * r + p * s;
        float w = m * r + q * s;
        if (t > 1.0F) {
            t = 1.0F;
        }

        if (u > 1.0F) {
            u = 1.0F;
        }

        if (v > 1.0F) {
            v = 1.0F;
        }

        if (w > 1.0F) {
            w = 1.0F;
        }

        int x = (int)(t * 255.0F);
        int y = (int)(u * 255.0F);
        int z = (int)(v * 255.0F);
        int ab = (int)(w * 255.0F);
        this.setPixelRGBA(i, j, x << 24 | y << 16 | z << 8 | ab << 0);
    }

    @Deprecated
    public int[] makePixelArray() {
        this.checkAllocated();
        int[] is = new int[this.getWidth() * this.getHeight()];

        for (int i = 0; i < this.getHeight(); i++) {
            for (int j = 0; j < this.getWidth(); j++) {
                int k = this.getPixelRGBA(j, i);
                int l = k >> 24 & 0xFF;
                int m = k >> 16 & 0xFF;
                int n = k >> 8 & 0xFF;
                int o = k >> 0 & 0xFF;
                int p = l << 24 | o << 16 | n << 8 | m;
                is[j + i * this.getWidth()] = p;
            }
        }

        return is;
    }

    public void upload(int i, int j, int k, boolean bl) {
        this.upload(i, j, k, 0, 0, this.width, this.height, bl);
    }

    public void upload(int i, int j, int k, int l, int m, int n, int o, boolean bl) {
        this.upload(i, j, k, l, m, n, o, false, false, bl);
    }

    public void upload(int i, int j, int k, int l, int m, int n, int o, boolean bl, boolean bl2, boolean bl3) {
        this.checkAllocated();
        setFilter(bl, bl3);
        setClamp(bl2);
        if (n == this.getWidth()) {
            GlStateManager.pixelStore(3314, 0);
        } else {
            GlStateManager.pixelStore(3314, this.getWidth());
        }

        GlStateManager.pixelStore(3316, l);
        GlStateManager.pixelStore(3315, m);
        GlStateManager.pixelStore(3317, 4);
        GlStateManager.texSubImage2D(3553, i, j, k, n, o, 6408, 5121, this.pixels);
    }

    public void downloadTexture(int i, boolean bl) {
        this.checkAllocated();
        GlStateManager.pixelStore(3333, 4);
        GlStateManager.getTexImage(3553, i, 6408, 5121, this.pixels);
        if (bl) {
            for (int j = 0; j < this.getHeight(); j++) {
                for (int k = 0; k < this.getWidth(); k++) {
                    this.setPixelRGBA(k, j, this.getPixelRGBA(k, j) | 0xFF000000);
                }
            }
        }
    }

    public void downloadFrameBuffer(boolean bl) {
        this.checkAllocated();
        GlStateManager.pixelStore(3333, 4);
        if (bl) {
            GlStateManager.pixelTransfer(3357, Float.MAX_VALUE);
        }

        GlStateManager.readPixels(0, 0, this.width, this.height, 6408, 5121, this.pixels);
        if (bl) {
            GlStateManager.pixelTransfer(3357, 0.0F);
        }
    }

    public void write(File file) throws IOException {
        this.write(file.toPath());
    }

    public void write(Path path) throws IOException {
        this.checkAllocated();

        try (WritableByteChannel writableByteChannel = Files.newByteChannel(path, OPEN_OPTIONS)) {
            NativeImage.WriteCallback writeCallback = new NativeImage.WriteCallback(writableByteChannel);
            if (!STBImageWrite.stbi_write_png_to_func(
                writeCallback, 0L, this.getWidth(), this.getHeight(), 4, MemoryUtil.memByteBuffer(this.pixels, this.size), 0
            )) {
                throw new IOException("Could not write image to the PNG file \"" + path.toAbsolutePath() + "\": " + STBImage.stbi_failure_reason());
            }

            writeCallback.throwIfException();
        }
    }

    public void copyFrom(NativeImage nativeImage) {
        this.checkAllocated();
        nativeImage.checkAllocated();
        if (this.width == nativeImage.width) {
            MemoryUtil.memCopy(nativeImage.pixels, this.pixels, Math.min(this.size, nativeImage.size));
        } else {
            int i = Math.min(this.getWidth(), nativeImage.getWidth());
            int j = Math.min(this.getHeight(), nativeImage.getHeight());

            for (int k = 0; k < j; k++) {
                int l = k * nativeImage.getWidth() * 4;
                int m = k * this.getWidth() * 4;
                MemoryUtil.memCopy(nativeImage.pixels + l, this.pixels + m, i);
            }
        }
    }

    public void fillRect(int i, int j, int k, int l, int m) {
        for (int n = j; n < j + l; n++) {
            for (int o = i; o < i + k; o++) {
                this.setPixelRGBA(o, n, m);
            }
        }
    }

    public void copyRect(int i, int j, int k, int l, int m, int n, boolean bl, boolean bl2) {
        for (int o = 0; o < n; o++) {
            for (int p = 0; p < m; p++) {
                int q = bl ? m - 1 - p : p;
                int r = bl2 ? n - 1 - o : o;
                int s = this.getPixelRGBA(i + p, j + o);
                this.setPixelRGBA(i + k + q, j + l + r, s);
            }
        }
    }

    public void flipY() {
        this.checkAllocated();

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            int i = this.getWidth() * 4;
            long l = memoryStack.nmalloc(i);

            for (int j = 0; j < this.getHeight() / 2; j++) {
                int k = j * this.getWidth() * 4;
                int m = (this.getHeight() - 1 - j) * this.getWidth() * 4;
                MemoryUtil.memCopy(this.pixels + k, l, i);
                MemoryUtil.memCopy(this.pixels + m, this.pixels + k, i);
                MemoryUtil.memCopy(l, this.pixels + m, i);
            }
        }
    }

    public void resizeSubRectTo(int i, int j, int k, int l, NativeImage nativeImage) {
        this.checkAllocated();
        STBImageResize.nstbir_resize_uint8(
            this.pixels + (i + j * this.getWidth()) * 4, k, l, this.getWidth() * 4, nativeImage.pixels, nativeImage.getWidth(), nativeImage.getHeight(), 0, 4
        );
    }

    public void untrack() {
        DebugMemoryUntracker.untrack(this.pixels);
    }

    @Environment(EnvType.CLIENT)
    static class WriteCallback extends STBIWriteCallback {
        private final WritableByteChannel output;
        private IOException exception;

        private WriteCallback(WritableByteChannel writableByteChannel) {
            this.output = writableByteChannel;
        }

        @Override
        public void invoke(long l, long m, int i) {
            ByteBuffer byteBuffer = getData(m, i);

            try {
                this.output.write(byteBuffer);
            } catch (IOException iOException) {
                this.exception = iOException;
            }
        }

        public void throwIfException() throws IOException {
            if (this.exception != null) {
                throw this.exception;
            }
        }
    }
}

