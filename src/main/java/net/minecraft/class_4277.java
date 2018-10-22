package net.minecraft;

import com.mojang.blaze3d.platform.GlStateManager;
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
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.TextureUtil;
import org.apache.commons.io.IOUtils;
import org.lwjgl.stb.STBIWriteCallback;
import org.lwjgl.stb.STBImage;
import org.lwjgl.stb.STBImageResize;
import org.lwjgl.stb.STBImageWrite;
import org.lwjgl.stb.STBTTFontinfo;
import org.lwjgl.stb.STBTruetype;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public final class class_4277 implements AutoCloseable {
    private static final Set<StandardOpenOption> field_20986 = EnumSet.of(
        StandardOpenOption.WRITE, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING
    );
    private final class_4277.class_4278 field_20987;
    private final int field_20988;
    private final int field_20989;
    private final boolean field_20990;
    private long field_20991;
    private final int field_20992;

    public class_4277(int i, int j, boolean bl) {
        this(class_4277.class_4278.RGBA, i, j, bl);
    }

    public class_4277(class_4277.class_4278 enum_, int i, int j, boolean bl) {
        this.field_20987 = enum_;
        this.field_20988 = i;
        this.field_20989 = j;
        this.field_20992 = i * j * enum_.method_19487();
        this.field_20990 = false;
        if (bl) {
            this.field_20991 = MemoryUtil.nmemCalloc(1L, this.field_20992);
        } else {
            this.field_20991 = MemoryUtil.nmemAlloc(this.field_20992);
        }
    }

    private class_4277(class_4277.class_4278 enum_, int i, int j, boolean bl, long l) {
        this.field_20987 = enum_;
        this.field_20988 = i;
        this.field_20989 = j;
        this.field_20990 = bl;
        this.field_20991 = l;
        this.field_20992 = i * j * enum_.method_19487();
    }

    @Override
    public String toString() {
        return "NativeImage["
            + this.field_20987
            + " "
            + this.field_20988
            + "x"
            + this.field_20989
            + "@"
            + this.field_20991
            + (this.field_20990 ? "S" : "N")
            + "]";
    }

    public static class_4277 method_19472(InputStream inputStream) throws IOException {
        return method_19468(class_4277.class_4278.RGBA, inputStream);
    }

    public static class_4277 method_19468(@Nullable class_4277.class_4278 enum_, InputStream inputStream) throws IOException {
        ByteBuffer byteBuffer = null;

        try {
            byteBuffer = TextureUtil.method_19533(inputStream);
            ((Buffer)byteBuffer).rewind();
            return method_19469(enum_, byteBuffer);
        } finally {
            MemoryUtil.memFree(byteBuffer);
            IOUtils.closeQuietly(inputStream);
        }
    }

    public static class_4277 method_19473(ByteBuffer byteBuffer) throws IOException {
        return method_19469(class_4277.class_4278.RGBA, byteBuffer);
    }

    public static class_4277 method_19469(@Nullable class_4277.class_4278 enum_, ByteBuffer byteBuffer) throws IOException {
        if (enum_ != null && !enum_.method_19498()) {
            throw new UnsupportedOperationException("Don't know how to read format " + enum_);
        }

        if (MemoryUtil.memAddress(byteBuffer) == 0L) {
            throw new IllegalArgumentException("Invalid buffer");
        }

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            IntBuffer intBuffer = memoryStack.mallocInt(1);
            IntBuffer intBuffer2 = memoryStack.mallocInt(1);
            IntBuffer intBuffer3 = memoryStack.mallocInt(1);
            ByteBuffer byteBuffer2 = STBImage.stbi_load_from_memory(byteBuffer, intBuffer, intBuffer2, intBuffer3, enum_ == null ? 0 : enum_.field_20997);
            if (byteBuffer2 == null) {
                throw new IOException("Could not load image: " + STBImage.stbi_failure_reason());
            } else {
                return new class_4277(
                    enum_ == null ? class_4277.class_4278.method_19491(intBuffer3.get(0)) : enum_,
                    intBuffer.get(0),
                    intBuffer2.get(0),
                    true,
                    MemoryUtil.memAddress(byteBuffer2)
                );
            }
        }
    }

    private static void method_19480(boolean bl) {
        if (bl) {
            GlStateManager.method_12294(3553, 10242, 10496);
            GlStateManager.method_12294(3553, 10243, 10496);
        } else {
            GlStateManager.method_12294(3553, 10242, 10497);
            GlStateManager.method_12294(3553, 10243, 10497);
        }
    }

    private static void method_19477(boolean bl, boolean bl2) {
        if (bl) {
            GlStateManager.method_12294(3553, 10241, bl2 ? 9987 : 9729);
            GlStateManager.method_12294(3553, 10240, 9729);
        } else {
            GlStateManager.method_12294(3553, 10241, bl2 ? 9986 : 9728);
            GlStateManager.method_12294(3553, 10240, 9728);
        }
    }

    private void method_19486() {
        if (this.field_20991 == 0L) {
            throw new IllegalStateException("Image is not allocated.");
        }
    }

    @Override
    public void close() {
        if (this.field_20991 != 0L) {
            if (this.field_20990) {
                STBImage.nstbi_image_free(this.field_20991);
            } else {
                MemoryUtil.nmemFree(this.field_20991);
            }
        }

        this.field_20991 = 0L;
    }

    public int method_19458() {
        return this.field_20988;
    }

    public int method_19478() {
        return this.field_20989;
    }

    public class_4277.class_4278 method_19481() {
        return this.field_20987;
    }

    public int method_19459(int i, int j) {
        if (this.field_20987 != class_4277.class_4278.RGBA) {
            throw new IllegalArgumentException(String.format("getPixelRGBA only works on RGBA images; have %s", this.field_20987));
        } else if (i <= this.field_20988 && j <= this.field_20989) {
            this.method_19486();
            return MemoryUtil.memIntBuffer(this.field_20991, this.field_20992).get(i + j * this.field_20988);
        } else {
            throw new IllegalArgumentException(String.format("(%s, %s) outside of image bounds (%s, %s)", i, j, this.field_20988, this.field_20989));
        }
    }

    public void method_19460(int i, int j, int k) {
        if (this.field_20987 != class_4277.class_4278.RGBA) {
            throw new IllegalArgumentException(String.format("getPixelRGBA only works on RGBA images; have %s", this.field_20987));
        }

        if (i <= this.field_20988 && j <= this.field_20989) {
            this.method_19486();
            MemoryUtil.memIntBuffer(this.field_20991, this.field_20992).put(i + j * this.field_20988, k);
        } else {
            throw new IllegalArgumentException(String.format("(%s, %s) outside of image bounds (%s, %s)", i, j, this.field_20988, this.field_20989));
        }
    }

    public byte method_19483(int i, int j) {
        if (!this.field_20987.method_19496()) {
            throw new IllegalArgumentException(String.format("no luminance or alpha in %s", this.field_20987));
        } else if (i <= this.field_20988 && j <= this.field_20989) {
            return MemoryUtil.memByteBuffer(this.field_20991, this.field_20992)
                .get((i + j * this.field_20988) * this.field_20987.method_19487() + this.field_20987.method_19497() / 8);
        } else {
            throw new IllegalArgumentException(String.format("(%s, %s) outside of image bounds (%s, %s)", i, j, this.field_20988, this.field_20989));
        }
    }

    public void method_19479(int i, int j, int k) {
        if (this.field_20987 != class_4277.class_4278.RGBA) {
            throw new UnsupportedOperationException("Can only call blendPixel with RGBA format");
        }

        int l = this.method_19459(i, j);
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
        this.method_19460(i, j, x << 24 | y << 16 | z << 8 | ab << 0);
    }

    @Deprecated
    public int[] method_19482() {
        if (this.field_20987 != class_4277.class_4278.RGBA) {
            throw new UnsupportedOperationException("can only call makePixelArray for RGBA images.");
        }

        this.method_19486();
        int[] is = new int[this.method_19458() * this.method_19478()];

        for (int i = 0; i < this.method_19478(); i++) {
            for (int j = 0; j < this.method_19458(); j++) {
                int k = this.method_19459(j, i);
                int l = k >> 24 & 0xFF;
                int m = k >> 16 & 0xFF;
                int n = k >> 8 & 0xFF;
                int o = k >> 0 & 0xFF;
                int p = l << 24 | o << 16 | n << 8 | m;
                is[j + i * this.method_19458()] = p;
            }
        }

        return is;
    }

    public void method_19466(int i, int j, int k, boolean bl) {
        this.method_19462(i, j, k, 0, 0, this.field_20988, this.field_20989, bl);
    }

    public void method_19462(int i, int j, int k, int l, int m, int n, int o, boolean bl) {
        this.method_19463(i, j, k, l, m, n, o, false, false, bl);
    }

    public void method_19463(int i, int j, int k, int l, int m, int n, int o, boolean bl, boolean bl2, boolean bl3) {
        this.method_19486();
        method_19477(bl, bl3);
        method_19480(bl2);
        if (n == this.method_19458()) {
            GlStateManager.method_12314(3314, 0);
        } else {
            GlStateManager.method_12314(3314, this.method_19458());
        }

        GlStateManager.method_12314(3316, l);
        GlStateManager.method_12314(3315, m);
        this.field_20987.method_19492();
        GlStateManager.method_19118(3553, i, j, k, n, o, this.field_20987.method_19493(), 5121, this.field_20991);
    }

    public void method_19467(int i, boolean bl) {
        this.method_19486();
        this.field_20987.method_19490();
        GlStateManager.method_19120(3553, i, this.field_20987.method_19493(), 5121, this.field_20991);
        if (bl && this.field_20987.method_19494()) {
            for (int j = 0; j < this.method_19478(); j++) {
                for (int k = 0; k < this.method_19458(); k++) {
                    this.method_19460(k, j, this.method_19459(k, j) | 255 << this.field_20987.method_19495());
                }
            }
        }
    }

    public void method_19476(boolean bl) {
        this.method_19486();
        this.field_20987.method_19490();
        if (bl) {
            GlStateManager.method_19122(3357, Float.MAX_VALUE);
        }

        GlStateManager.method_19119(0, 0, this.field_20988, this.field_20989, this.field_20987.method_19493(), 5121, this.field_20991);
        if (bl) {
            GlStateManager.method_19122(3357, 0.0F);
        }
    }

    public void method_19471(File file) throws IOException {
        this.method_19474(file.toPath());
    }

    public void method_19475(STBTTFontinfo sTBTTFontinfo, int i, int j, int k, float f, float g, float h, float l, int m, int n) {
        if (m < 0 || m + j > this.method_19458() || n < 0 || n + k > this.method_19478()) {
            throw new IllegalArgumentException(
                String.format("Out of bounds: start: (%s, %s) (size: %sx%s); size: %sx%s", m, n, j, k, this.method_19458(), this.method_19478())
            );
        }

        if (this.field_20987.method_19487() != 1) {
            throw new IllegalArgumentException("Can only write fonts into 1-component images.");
        }

        STBTruetype.nstbtt_MakeGlyphBitmapSubpixel(
            sTBTTFontinfo.address(), this.field_20991 + m + n * this.method_19458(), j, k, this.method_19458(), f, g, h, l, i
        );
    }

    public void method_19474(Path path) throws IOException {
        if (!this.field_20987.method_19498()) {
            throw new UnsupportedOperationException("Don't know how to write format " + this.field_20987);
        }

        this.method_19486();

        try (WritableByteChannel writableByteChannel = Files.newByteChannel(path, field_20986)) {
            class_4277.class_4280 sTBIWriteCallback = new class_4277.class_4280(writableByteChannel);

            try {
                if (!STBImageWrite.stbi_write_png_to_func(
                    sTBIWriteCallback,
                    0L,
                    this.method_19458(),
                    this.method_19478(),
                    this.field_20987.method_19487(),
                    MemoryUtil.memByteBuffer(this.field_20991, this.field_20992),
                    0
                )) {
                    throw new IOException("Could not write image to the PNG file \"" + path.toAbsolutePath() + "\": " + STBImage.stbi_failure_reason());
                }
            } finally {
                sTBIWriteCallback.free();
            }

            sTBIWriteCallback.method_19500();
        }
    }

    public void method_19470(class_4277 autoCloseable) {
        if (autoCloseable.method_19481() != this.field_20987) {
            throw new UnsupportedOperationException("Image formats don't match.");
        }

        int i = this.field_20987.method_19487();
        this.method_19486();
        autoCloseable.method_19486();
        if (this.field_20988 == autoCloseable.field_20988) {
            MemoryUtil.memCopy(autoCloseable.field_20991, this.field_20991, Math.min(this.field_20992, autoCloseable.field_20992));
        } else {
            int j = Math.min(this.method_19458(), autoCloseable.method_19458());
            int k = Math.min(this.method_19478(), autoCloseable.method_19478());

            for (int l = 0; l < k; l++) {
                int m = l * autoCloseable.method_19458() * i;
                int n = l * this.method_19458() * i;
                MemoryUtil.memCopy(autoCloseable.field_20991 + m, this.field_20991 + n, j);
            }
        }
    }

    public void method_19461(int i, int j, int k, int l, int m) {
        for (int n = j; n < j + l; n++) {
            for (int o = i; o < i + k; o++) {
                this.method_19460(o, n, m);
            }
        }
    }

    public void method_19464(int i, int j, int k, int l, int m, int n, boolean bl, boolean bl2) {
        for (int o = 0; o < n; o++) {
            for (int p = 0; p < m; p++) {
                int q = bl ? m - 1 - p : p;
                int r = bl2 ? n - 1 - o : o;
                int s = this.method_19459(i + p, j + o);
                this.method_19460(i + k + q, j + l + r, s);
            }
        }
    }

    public void method_19484() {
        this.method_19486();

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            int i = this.field_20987.method_19487();
            int j = this.method_19458() * i;
            long l = memoryStack.nmalloc(j);

            for (int k = 0; k < this.method_19478() / 2; k++) {
                int m = k * this.method_19458() * i;
                int n = (this.method_19478() - 1 - k) * this.method_19458() * i;
                MemoryUtil.memCopy(this.field_20991 + m, l, j);
                MemoryUtil.memCopy(this.field_20991 + n, this.field_20991 + m, j);
                MemoryUtil.memCopy(l, this.field_20991 + n, j);
            }
        }
    }

    public void method_19465(int i, int j, int k, int l, class_4277 autoCloseable) {
        this.method_19486();
        if (autoCloseable.method_19481() != this.field_20987) {
            throw new UnsupportedOperationException("resizeSubRectTo only works for images of the same format.");
        }

        int m = this.field_20987.method_19487();
        STBImageResize.nstbir_resize_uint8(
            this.field_20991 + (i + j * this.method_19458()) * m,
            k,
            l,
            this.method_19458() * m,
            autoCloseable.field_20991,
            autoCloseable.method_19458(),
            autoCloseable.method_19478(),
            0,
            m
        );
    }

    public void method_19485() {
        class_4105.method_18147(this.field_20991);
    }

    @Environment(EnvType.CLIENT)
    public enum class_4278 {
        RGBA(4, 6408, true, true, true, false, true, 0, 8, 16, 255, 24, true),
        RGB(3, 6407, true, true, true, false, false, 0, 8, 16, 255, 255, true),
        LUMINANCE_ALPHA(2, 6410, false, false, false, true, true, 255, 255, 255, 0, 8, true),
        LUMINANCE(1, 6409, false, false, false, true, false, 0, 0, 0, 0, 255, true);

        private final int field_20997;
        private final int field_20998;
        private final boolean field_20999;
        private final boolean field_21000;
        private final boolean field_21001;
        private final boolean field_21002;
        private final boolean field_21003;
        private final int field_21004;
        private final int field_21005;
        private final int field_21006;
        private final int field_21007;
        private final int field_21008;
        private final boolean field_21009;

        class_4278(int i, int j, boolean bl, boolean bl2, boolean bl3, boolean bl4, boolean bl5, int k, int l, int m, int n, int o, boolean bl6) {
            this.field_20997 = i;
            this.field_20998 = j;
            this.field_20999 = bl;
            this.field_21000 = bl2;
            this.field_21001 = bl3;
            this.field_21002 = bl4;
            this.field_21003 = bl5;
            this.field_21004 = k;
            this.field_21005 = l;
            this.field_21006 = m;
            this.field_21007 = n;
            this.field_21008 = o;
            this.field_21009 = bl6;
        }

        public int method_19487() {
            return this.field_20997;
        }

        public void method_19490() {
            GlStateManager.method_12314(3333, this.method_19487());
        }

        public void method_19492() {
            GlStateManager.method_12314(3317, this.method_19487());
        }

        public int method_19493() {
            return this.field_20998;
        }

        public boolean method_19494() {
            return this.field_21003;
        }

        public int method_19495() {
            return this.field_21008;
        }

        public boolean method_19496() {
            return this.field_21002 || this.field_21003;
        }

        public int method_19497() {
            return this.field_21002 ? this.field_21007 : this.field_21008;
        }

        public boolean method_19498() {
            return this.field_21009;
        }

        private static class_4277.class_4278 method_19491(int i) {
            switch (i) {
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
    public enum class_4279 {
        RGBA(6408),
        RGB(6407),
        LUMINANCE_ALPHA(6410),
        LUMINANCE(6409),
        INTENSITY(32841);

        private final int field_21016;

        class_4279(int i) {
            this.field_21016 = i;
        }

        int method_19499() {
            return this.field_21016;
        }
    }

    @Environment(EnvType.CLIENT)
    static class class_4280 extends STBIWriteCallback {
        private final WritableByteChannel field_21018;
        private IOException field_21019;

        private class_4280(WritableByteChannel writableByteChannel) {
            this.field_21018 = writableByteChannel;
        }

        @Override
        public void invoke(long l, long m, int i) {
            ByteBuffer byteBuffer = getData(m, i);

            try {
                this.field_21018.write(byteBuffer);
            } catch (IOException iOException) {
                this.field_21019 = iOException;
            }
        }

        public void method_19500() throws IOException {
            if (this.field_21019 != null) {
                throw this.field_21019;
            }
        }
    }
}

