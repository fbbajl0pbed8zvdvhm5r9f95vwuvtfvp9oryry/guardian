package net.minecraft.unmapped;

import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.blaze3d.font.RawGlyph;
import com.mojang.blaze3d.platform.NativeImage;
import it.unimi.dsi.fastutil.chars.CharArraySet;
import it.unimi.dsi.fastutil.chars.CharSet;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.stb.STBTTFontinfo;
import org.lwjgl.stb.STBTruetype;
import org.lwjgl.system.MemoryStack;

@Environment(EnvType.CLIENT)
public class C_3133390 implements GlyphProvider {
    private static final Logger f_9590872 = LogManager.getLogger();
    private final STBTTFontinfo f_3048562;
    private final float f_4824026;
    private final CharSet f_4592524 = new CharArraySet();
    private final float f_6003537;
    private final float f_0867679;
    private final float f_2529025;
    private final float f_0696110;

    public C_3133390(STBTTFontinfo sTBTTFontinfo, float f, float g, float h, float i, String string) {
        this.f_3048562 = sTBTTFontinfo;
        this.f_4824026 = g;
        string.chars().forEach(ix -> this.f_4592524.add((char)(ix & 65535)));
        this.f_6003537 = h * g;
        this.f_0867679 = i * g;
        this.f_2529025 = STBTruetype.stbtt_ScaleForPixelHeight(sTBTTFontinfo, f * g);

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            IntBuffer intBuffer = memoryStack.mallocInt(1);
            IntBuffer intBuffer2 = memoryStack.mallocInt(1);
            IntBuffer intBuffer3 = memoryStack.mallocInt(1);
            STBTruetype.stbtt_GetFontVMetrics(sTBTTFontinfo, intBuffer, intBuffer2, intBuffer3);
            this.f_0696110 = intBuffer.get(0) * this.f_2529025;
        }
    }

    @Nullable
    public C_3133390.C_6583539 getGlyph(char c) {
        if (this.f_4592524.contains(c)) {
            return null;
        }

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            IntBuffer intBuffer = memoryStack.mallocInt(1);
            IntBuffer intBuffer2 = memoryStack.mallocInt(1);
            IntBuffer intBuffer3 = memoryStack.mallocInt(1);
            IntBuffer intBuffer4 = memoryStack.mallocInt(1);
            int i = STBTruetype.stbtt_FindGlyphIndex(this.f_3048562, c);
            if (i == 0) {
                return null;
            } else {
                STBTruetype.stbtt_GetGlyphBitmapBoxSubpixel(
                    this.f_3048562, i, this.f_2529025, this.f_2529025, this.f_6003537, this.f_0867679, intBuffer, intBuffer2, intBuffer3, intBuffer4
                );
                int j = intBuffer3.get(0) - intBuffer.get(0);
                int k = intBuffer4.get(0) - intBuffer2.get(0);
                if (j != 0 && k != 0) {
                    IntBuffer intBuffer5 = memoryStack.mallocInt(1);
                    IntBuffer intBuffer6 = memoryStack.mallocInt(1);
                    STBTruetype.stbtt_GetGlyphHMetrics(this.f_3048562, i, intBuffer5, intBuffer6);
                    return new C_3133390.C_6583539(
                        intBuffer.get(0),
                        intBuffer3.get(0),
                        -intBuffer2.get(0),
                        -intBuffer4.get(0),
                        intBuffer5.get(0) * this.f_2529025,
                        intBuffer6.get(0) * this.f_2529025,
                        i
                    );
                } else {
                    return null;
                }
            }
        }
    }

    public static STBTTFontinfo m_3879790(ByteBuffer byteBuffer) throws IOException {
        STBTTFontinfo sTBTTFontinfo = STBTTFontinfo.create();
        if (!STBTruetype.stbtt_InitFont(sTBTTFontinfo, byteBuffer)) {
            throw new IOException("Invalid ttf");
        } else {
            return sTBTTFontinfo;
        }
    }

    @Environment(EnvType.CLIENT)
    class C_6583539 implements RawGlyph {
        private final int f_4330525;
        private final int f_2614469;
        private final float f_2529192;
        private final float f_1035191;
        private final float f_2438363;
        private final int f_0383468;

        private C_6583539(int i, int j, int k, int l, float f, float g, int m) {
            this.f_4330525 = j - i;
            this.f_2614469 = k - l;
            this.f_2438363 = f / C_3133390.this.f_4824026;
            this.f_2529192 = (g + i + C_3133390.this.f_6003537) / C_3133390.this.f_4824026;
            this.f_1035191 = (C_3133390.this.f_0696110 - k + C_3133390.this.f_0867679) / C_3133390.this.f_4824026;
            this.f_0383468 = m;
        }

        @Override
        public int getPixelWidth() {
            return this.f_4330525;
        }

        @Override
        public int getPixelHeight() {
            return this.f_2614469;
        }

        @Override
        public float getOversample() {
            return C_3133390.this.f_4824026;
        }

        @Override
        public float getAdvance() {
            return this.f_2438363;
        }

        @Override
        public float getBearingX() {
            return this.f_2529192;
        }

        @Override
        public float getBearingY() {
            return this.f_1035191;
        }

        @Override
        public void upload(int i, int j) {
            try (NativeImage nativeImage = new NativeImage(NativeImage.Format.LUMINANCE, this.f_4330525, this.f_2614469, false)) {
                nativeImage.copyFromFont(
                    C_3133390.this.f_3048562,
                    this.f_0383468,
                    this.f_4330525,
                    this.f_2614469,
                    C_3133390.this.f_2529025,
                    C_3133390.this.f_2529025,
                    C_3133390.this.f_6003537,
                    C_3133390.this.f_0867679,
                    0,
                    0
                );
                nativeImage.upload(0, i, j, 0, 0, this.f_4330525, this.f_2614469, false);
            }
        }

        @Override
        public boolean isColored() {
            return false;
        }
    }
}

