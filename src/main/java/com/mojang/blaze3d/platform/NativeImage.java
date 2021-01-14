package com.mojang.blaze3d.platform;

import com.google.common.base.Charsets;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.channels.Channels;
import java.nio.channels.WritableByteChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Base64;
import java.util.EnumSet;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.stb.STBIWriteCallback;
import org.lwjgl.stb.STBImage;
import org.lwjgl.stb.STBImageResize;
import org.lwjgl.stb.STBImageWrite;
import org.lwjgl.stb.STBTTFontinfo;
import org.lwjgl.stb.STBTruetype;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public final class NativeImage implements AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Set<StandardOpenOption> OPEN_OPTIONS = EnumSet.of(
        StandardOpenOption.WRITE, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING
    );
    private final NativeImage.Format format;
    private final int width;
    private final int height;
    private final boolean useStbFree;
    private long pixels;
    private final long size;

    public NativeImage(int width, int height, boolean bl) {
        this(NativeImage.Format.RGBA, width, height, bl);
    }

    public NativeImage(NativeImage.Format format, int width, int height, boolean bl) {
        this.format = format;
        this.width = width;
        this.height = height;
        this.size = (long)width * height * format.components();
        this.useStbFree = false;
        if (bl) {
            this.pixels = MemoryUtil.nmemCalloc(1L, this.size);
        } else {
            this.pixels = MemoryUtil.nmemAlloc(this.size);
        }
    }

    private NativeImage(NativeImage.Format format, int width, int height, boolean useStbFree, long pixels) {
        this.format = format;
        this.width = width;
        this.height = height;
        this.useStbFree = useStbFree;
        this.pixels = pixels;
        this.size = width * height * format.components();
    }

    @Override
    public String toString() {
        return "NativeImage[" + this.format + " " + this.width + "x" + this.height + "@" + this.pixels + (this.useStbFree ? "S" : "N") + "]";
    }

    public static NativeImage read(InputStream textureStream) throws IOException {
        return read(NativeImage.Format.RGBA, textureStream);
    }

    public static NativeImage read(@Nullable NativeImage.Format format, InputStream textureStream) throws IOException {
        ByteBuffer byteBuffer = null;

        try {
            byteBuffer = TextureUtil.readResource(textureStream);
            ((Buffer)byteBuffer).rewind();
            return read(format, byteBuffer);
        } finally {
            MemoryUtil.memFree(byteBuffer);
            IOUtils.closeQuietly(textureStream);
        }
    }

    public static NativeImage read(ByteBuffer textureData) throws IOException {
        return read(NativeImage.Format.RGBA, textureData);
    }

    public static NativeImage read(@Nullable NativeImage.Format format, ByteBuffer textureData) throws IOException {
        if (format != null && !format.supportedByStb()) {
            throw new UnsupportedOperationException("Don't know how to read format " + format);
        }

        if (MemoryUtil.memAddress(textureData) == 0L) {
            throw new IllegalArgumentException("Invalid buffer");
        }

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            IntBuffer intBuffer = memoryStack.mallocInt(1);
            IntBuffer intBuffer2 = memoryStack.mallocInt(1);
            IntBuffer intBuffer3 = memoryStack.mallocInt(1);
            ByteBuffer byteBuffer = STBImage.stbi_load_from_memory(textureData, intBuffer, intBuffer2, intBuffer3, format == null ? 0 : format.components);
            if (byteBuffer == null) {
                throw new IOException("Could not load image: " + STBImage.stbi_failure_reason());
            } else {
                return new NativeImage(
                    format == null ? NativeImage.Format.getStbFormat(intBuffer3.get(0)) : format,
                    intBuffer.get(0),
                    intBuffer2.get(0),
                    true,
                    MemoryUtil.memAddress(byteBuffer)
                );
            }
        }
    }

    private static void setClamp(boolean bl) {
        RenderSystem.assertThread(RenderSystem::isOnRenderThreadOrInit);
        if (bl) {
            GlStateManager._texParameter(3553, 10242, 10496);
            GlStateManager._texParameter(3553, 10243, 10496);
        } else {
            GlStateManager._texParameter(3553, 10242, 10497);
            GlStateManager._texParameter(3553, 10243, 10497);
        }
    }

    private static void setFilter(boolean linear, boolean mipmap) {
        RenderSystem.assertThread(RenderSystem::isOnRenderThreadOrInit);
        if (linear) {
            GlStateManager._texParameter(3553, 10241, mipmap ? 9987 : 9729);
            GlStateManager._texParameter(3553, 10240, 9729);
        } else {
            GlStateManager._texParameter(3553, 10241, mipmap ? 9986 : 9728);
            GlStateManager._texParameter(3553, 10240, 9728);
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

    public NativeImage.Format format() {
        return this.format;
    }

    public int getPixelRGBA(int x, int y) {
        if (this.format != NativeImage.Format.RGBA) {
            throw new IllegalArgumentException(String.format("getPixelRGBA only works on RGBA images; have %s", this.format));
        } else if (x <= this.width && y <= this.height) {
            this.checkAllocated();
            long l = (x + y * this.width) * 4;
            return MemoryUtil.memGetInt(this.pixels + l);
        } else {
            throw new IllegalArgumentException(String.format("(%s, %s) outside of image bounds (%s, %s)", x, y, this.width, this.height));
        }
    }

    public void setPixelRGBA(int x, int y, int abgrColor) {
        if (this.format != NativeImage.Format.RGBA) {
            throw new IllegalArgumentException(String.format("getPixelRGBA only works on RGBA images; have %s", this.format));
        }

        if (x <= this.width && y <= this.height) {
            this.checkAllocated();
            long l = (x + y * this.width) * 4;
            MemoryUtil.memPutInt(this.pixels + l, abgrColor);
        } else {
            throw new IllegalArgumentException(String.format("(%s, %s) outside of image bounds (%s, %s)", x, y, this.width, this.height));
        }
    }

    public byte getLuminanceOrAlpha(int x, int y) {
        if (!this.format.hasLuminanceOrAlpha()) {
            throw new IllegalArgumentException(String.format("no luminance or alpha in %s", this.format));
        } else if (x <= this.width && y <= this.height) {
            int i = (x + y * this.width) * this.format.components() + this.format.luminanceOrAlphaOffset() / 8;
            return MemoryUtil.memGetByte(this.pixels + i);
        } else {
            throw new IllegalArgumentException(String.format("(%s, %s) outside of image bounds (%s, %s)", x, y, this.width, this.height));
        }
    }

    @Deprecated
    public int[] makePixelArray() {
        if (this.format != NativeImage.Format.RGBA) {
            throw new UnsupportedOperationException("can only call makePixelArray for RGBA images.");
        }

        this.checkAllocated();
        int[] is = new int[this.getWidth() * this.getHeight()];

        for (int i = 0; i < this.getHeight(); i++) {
            for (int j = 0; j < this.getWidth(); j++) {
                int k = this.getPixelRGBA(j, i);
                int l = getA(k);
                int m = getB(k);
                int n = getG(k);
                int o = getR(k);
                int p = l << 24 | o << 16 | n << 8 | m;
                is[j + i * this.getWidth()] = p;
            }
        }

        return is;
    }

    public void upload(int level, int xOffset, int yOffset, boolean mipmap) {
        this.upload(level, xOffset, yOffset, 0, 0, this.width, this.height, false, mipmap);
    }

    public void upload(int level, int xOffset, int yOffset, int unpackSkipPixels, int unpackSkipRows, int width, int height, boolean mipmap, boolean autoClose) {
        this.upload(level, xOffset, yOffset, unpackSkipPixels, unpackSkipRows, width, height, false, false, mipmap, autoClose);
    }

    public void upload(
        int level,
        int xOffset,
        int yOffset,
        int unpackSkipPixels,
        int unpackSkipRows,
        int width,
        int height,
        boolean blur,
        boolean clamp,
        boolean mipmap,
        boolean autoClose
    ) {
        if (!RenderSystem.isOnRenderThreadOrInit()) {
            RenderSystem.recordRenderCall(
                () -> this._upload(level, xOffset, yOffset, unpackSkipPixels, unpackSkipRows, width, height, blur, clamp, mipmap, autoClose)
            );
        } else {
            this._upload(level, xOffset, yOffset, unpackSkipPixels, unpackSkipRows, width, height, blur, clamp, mipmap, autoClose);
        }
    }

    private void _upload(
        int level,
        int xOffset,
        int yOffset,
        int unpackSkipPixels,
        int unpackSkipRows,
        int width,
        int height,
        boolean blur,
        boolean clamp,
        boolean mipmap,
        boolean autoClose
    ) {
        RenderSystem.assertThread(RenderSystem::isOnRenderThreadOrInit);
        this.checkAllocated();
        setFilter(blur, mipmap);
        setClamp(clamp);
        if (width == this.getWidth()) {
            GlStateManager._pixelStore(3314, 0);
        } else {
            GlStateManager._pixelStore(3314, this.getWidth());
        }

        GlStateManager._pixelStore(3316, unpackSkipPixels);
        GlStateManager._pixelStore(3315, unpackSkipRows);
        this.format.setUnpackPixelStoreState();
        GlStateManager._texSubImage2D(3553, level, xOffset, yOffset, width, height, this.format.glFormat(), 5121, this.pixels);
        if (autoClose) {
            this.close();
        }
    }

    public void downloadTexture(int level, boolean opaque) {
        RenderSystem.assertThread(RenderSystem::isOnRenderThread);
        this.checkAllocated();
        this.format.setPackPixelStoreState();
        GlStateManager._getTexImage(3553, level, this.format.glFormat(), 5121, this.pixels);
        if (opaque && this.format.hasAlpha()) {
            for (int i = 0; i < this.getHeight(); i++) {
                for (int j = 0; j < this.getWidth(); j++) {
                    this.setPixelRGBA(j, i, this.getPixelRGBA(j, i) | 255 << this.format.alphaOffset());
                }
            }
        }
    }

    public void writeToFile(File file) throws IOException {
        this.writeToFile(file.toPath());
    }

    /**
     * Renders given glyph into this image
     */
    public void copyFromFont(STBTTFontinfo info, int glyphIndex, int width, int height, float scaleX, float scaleY, float shiftX, float shiftY, int x, int y) {
        if (x < 0 || x + width > this.getWidth() || y < 0 || y + height > this.getHeight()) {
            throw new IllegalArgumentException(
                String.format("Out of bounds: start: (%s, %s) (size: %sx%s); size: %sx%s", x, y, width, height, this.getWidth(), this.getHeight())
            );
        }

        if (this.format.components() != 1) {
            throw new IllegalArgumentException("Can only write fonts into 1-component images.");
        }

        STBTruetype.nstbtt_MakeGlyphBitmapSubpixel(
            info.address(), this.pixels + x + y * this.getWidth(), width, height, this.getWidth(), scaleX, scaleY, shiftX, shiftY, glyphIndex
        );
    }

    public void writeToFile(Path path) throws IOException {
        if (!this.format.supportedByStb()) {
            throw new UnsupportedOperationException("Don't know how to write format " + this.format);
        }

        this.checkAllocated();

        try (WritableByteChannel writableByteChannel = Files.newByteChannel(path, OPEN_OPTIONS)) {
            if (!this.writeToChannel(writableByteChannel)) {
                throw new IOException("Could not write image to the PNG file \"" + path.toAbsolutePath() + "\": " + STBImage.stbi_failure_reason());
            }
        }
    }

    public byte[] asByteArray() throws IOException {
        try (
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            WritableByteChannel writableByteChannel = Channels.newChannel(byteArrayOutputStream);
        ) {
            if (!this.writeToChannel(writableByteChannel)) {
                throw new IOException("Could not write image to byte array: " + STBImage.stbi_failure_reason());
            } else {
                return byteArrayOutputStream.toByteArray();
            }
        }
    }

    private boolean writeToChannel(WritableByteChannel channel) throws IOException {
        NativeImage.WriteCallback writeCallback = new NativeImage.WriteCallback(channel);

        try {
            int i = Math.min(this.getHeight(), Integer.MAX_VALUE / this.getWidth() / this.format.components());
            if (i < this.getHeight()) {
                LOGGER.warn("Dropping image height from {} to {} to fit the size into 32-bit signed int", this.getHeight(), i);
            }

            if (STBImageWrite.nstbi_write_png_to_func(writeCallback.address(), 0L, this.getWidth(), i, this.format.components(), this.pixels, 0) == 0) {
                return false;
            }

            writeCallback.throwIfException();
            return true;
        } finally {
            writeCallback.free();
        }
    }

    public void copyFrom(NativeImage other) {
        if (other.format() != this.format) {
            throw new UnsupportedOperationException("Image formats don't match.");
        }

        int i = this.format.components();
        this.checkAllocated();
        other.checkAllocated();
        if (this.width == other.width) {
            MemoryUtil.memCopy(other.pixels, this.pixels, Math.min(this.size, other.size));
        } else {
            int j = Math.min(this.getWidth(), other.getWidth());
            int k = Math.min(this.getHeight(), other.getHeight());

            for (int l = 0; l < k; l++) {
                int m = l * other.getWidth() * i;
                int n = l * this.getWidth() * i;
                MemoryUtil.memCopy(other.pixels + m, this.pixels + n, j);
            }
        }
    }

    public void fillRect(int x, int y, int width, int height, int value) {
        for (int i = y; i < y + height; i++) {
            for (int j = x; j < x + width; j++) {
                this.setPixelRGBA(j, i, value);
            }
        }
    }

    public void copyRect(int xFrom, int yFrom, int xToDelta, int yToDelta, int width, int height, boolean mirrorX, boolean mirrorY) {
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                int k = mirrorX ? width - 1 - j : j;
                int l = mirrorY ? height - 1 - i : i;
                int m = this.getPixelRGBA(xFrom + j, yFrom + i);
                this.setPixelRGBA(xFrom + xToDelta + k, yFrom + yToDelta + l, m);
            }
        }
    }

    public void flipY() {
        this.checkAllocated();

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            int i = this.format.components();
            int j = this.getWidth() * i;
            long l = memoryStack.nmalloc(j);

            for (int k = 0; k < this.getHeight() / 2; k++) {
                int m = k * this.getWidth() * i;
                int n = (this.getHeight() - 1 - k) * this.getWidth() * i;
                MemoryUtil.memCopy(this.pixels + m, l, j);
                MemoryUtil.memCopy(this.pixels + n, this.pixels + m, j);
                MemoryUtil.memCopy(l, this.pixels + n, j);
            }
        }
    }

    public void resizeSubRectTo(int x, int y, int width, int height, NativeImage image) {
        this.checkAllocated();
        if (image.format() != this.format) {
            throw new UnsupportedOperationException("resizeSubRectTo only works for images of the same format.");
        }

        int i = this.format.components();
        STBImageResize.nstbir_resize_uint8(
            this.pixels + (x + y * this.getWidth()) * i, width, height, this.getWidth() * i, image.pixels, image.getWidth(), image.getHeight(), 0, i
        );
    }

    public void untrack() {
        DebugMemoryUntracker.untrack(this.pixels);
    }

    public static NativeImage fromBase64(String string) throws IOException {
        byte[] bs = Base64.getDecoder().decode(string.replaceAll("\n", "").getBytes(Charsets.UTF_8));

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            ByteBuffer byteBuffer = memoryStack.malloc(bs.length);
            byteBuffer.put(bs);
            ((Buffer)byteBuffer).rewind();
            return read(byteBuffer);
        }
    }

    public static int getA(int abgrColor) {
        return abgrColor >> 24 & 0xFF;
    }

    public static int getR(int abgrColor) {
        return abgrColor >> 0 & 0xFF;
    }

    public static int getG(int abgrColor) {
        return abgrColor >> 8 & 0xFF;
    }

    public static int getB(int abgrColor) {
        return abgrColor >> 16 & 0xFF;
    }

    public static int combine(int alpha, int blue, int green, int red) {
        return (alpha & 0xFF) << 24 | (blue & 0xFF) << 16 | (green & 0xFF) << 8 | (red & 0xFF) << 0;
    }

    @Environment(EnvType.CLIENT)
    public enum Format {
        RGBA(4, 6408, true, true, true, false, true, 0, 8, 16, 255, 24, true),
        RGB(3, 6407, true, true, true, false, false, 0, 8, 16, 255, 255, true),
        LUMINANCE_ALPHA(2, 6410, false, false, false, true, true, 255, 255, 255, 0, 8, true),
        LUMINANCE(1, 6409, false, false, false, true, false, 0, 0, 0, 0, 255, true);

        private final int components;
        private final int glFormat;
        private final boolean hasRed;
        private final boolean hasGreen;
        private final boolean hasBlue;
        private final boolean hasLuminance;
        private final boolean hasAlpha;
        private final int redOffset;
        private final int greenOffset;
        private final int blueOffset;
        private final int luminanceOffset;
        private final int alphaOffset;
        private final boolean supportedByStb;

        Format(
            int components,
            int glFormat,
            boolean hasRed,
            boolean hasGreen,
            boolean hasBlue,
            boolean hasLuminance,
            boolean hasAlpha,
            int redOffset,
            int greenOffset,
            int blueOffset,
            int luminanceOffset,
            int alphaOffset,
            boolean supportedByStb
        ) {
            this.components = components;
            this.glFormat = glFormat;
            this.hasRed = hasRed;
            this.hasGreen = hasGreen;
            this.hasBlue = hasBlue;
            this.hasLuminance = hasLuminance;
            this.hasAlpha = hasAlpha;
            this.redOffset = redOffset;
            this.greenOffset = greenOffset;
            this.blueOffset = blueOffset;
            this.luminanceOffset = luminanceOffset;
            this.alphaOffset = alphaOffset;
            this.supportedByStb = supportedByStb;
        }

        public int components() {
            return this.components;
        }

        public void setPackPixelStoreState() {
            RenderSystem.assertThread(RenderSystem::isOnRenderThread);
            GlStateManager._pixelStore(3333, this.components());
        }

        public void setUnpackPixelStoreState() {
            RenderSystem.assertThread(RenderSystem::isOnRenderThreadOrInit);
            GlStateManager._pixelStore(3317, this.components());
        }

        public int glFormat() {
            return this.glFormat;
        }

        public boolean hasAlpha() {
            return this.hasAlpha;
        }

        public int alphaOffset() {
            return this.alphaOffset;
        }

        public boolean hasLuminanceOrAlpha() {
            return this.hasLuminance || this.hasAlpha;
        }

        public int luminanceOrAlphaOffset() {
            return this.hasLuminance ? this.luminanceOffset : this.alphaOffset;
        }

        public boolean supportedByStb() {
            return this.supportedByStb;
        }

        private static NativeImage.Format getStbFormat(int channels) {
            switch (channels) {
                case 1:
                    return LUMINANCE;
                case 2:
                    return LUMINANCE_ALPHA;
                case 3:
                    return RGB;
                case 4:
                default:
                    return RGBA;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public enum InternalGlFormat {
        RGBA(6408),
        RGB(6407),
        LUMINANCE_ALPHA(6410),
        LUMINANCE(6409),
        INTENSITY(32841);

        private final int glFormat;

        InternalGlFormat(int glFormat) {
            this.glFormat = glFormat;
        }

        int glFormat() {
            return this.glFormat;
        }
    }

    @Environment(EnvType.CLIENT)
    static class WriteCallback extends STBIWriteCallback {
        private final WritableByteChannel output;
        @Nullable
        private IOException exception;

        private WriteCallback(WritableByteChannel output) {
            this.output = output;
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

