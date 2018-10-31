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
public class C_21274231 implements GlyphProvider {
    private static final Logger f_41232190 = LogManager.getLogger();
    private final STBTTFontinfo f_74451304;
    private final float f_55580760;
    private final CharSet f_30884689 = new CharArraySet();
    private final float f_79538923;
    private final float f_67253673;
    private final float f_63288419;
    private final float f_50162620;

    public C_21274231(STBTTFontinfo sTBTTFontinfo, float f, float g, float h, float i, String string) {
        this.f_74451304 = sTBTTFontinfo;
        this.f_55580760 = g;
        string.chars().forEach(ix -> this.f_30884689.add((char)(ix & 65535)));
        this.f_79538923 = h * g;
        this.f_67253673 = i * g;
        this.f_63288419 = STBTruetype.stbtt_ScaleForPixelHeight(sTBTTFontinfo, f * g);

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            IntBuffer intBuffer = memoryStack.mallocInt(1);
            IntBuffer intBuffer2 = memoryStack.mallocInt(1);
            IntBuffer intBuffer3 = memoryStack.mallocInt(1);
            STBTruetype.stbtt_GetFontVMetrics(sTBTTFontinfo, intBuffer, intBuffer2, intBuffer3);
            this.f_50162620 = intBuffer.get(0) * this.f_63288419;
        }
    }

    @Nullable
    public C_21274231.C_94501902 getGlyph(char c) {
        if (this.f_30884689.contains(c)) {
            return null;
        }

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            IntBuffer intBuffer = memoryStack.mallocInt(1);
            IntBuffer intBuffer2 = memoryStack.mallocInt(1);
            IntBuffer intBuffer3 = memoryStack.mallocInt(1);
            IntBuffer intBuffer4 = memoryStack.mallocInt(1);
            int i = STBTruetype.stbtt_FindGlyphIndex(this.f_74451304, c);
            if (i == 0) {
                return null;
            } else {
                STBTruetype.stbtt_GetGlyphBitmapBoxSubpixel(
                    this.f_74451304, i, this.f_63288419, this.f_63288419, this.f_79538923, this.f_67253673, intBuffer, intBuffer2, intBuffer3, intBuffer4
                );
                int j = intBuffer3.get(0) - intBuffer.get(0);
                int k = intBuffer4.get(0) - intBuffer2.get(0);
                if (j != 0 && k != 0) {
                    IntBuffer intBuffer5 = memoryStack.mallocInt(1);
                    IntBuffer intBuffer6 = memoryStack.mallocInt(1);
                    STBTruetype.stbtt_GetGlyphHMetrics(this.f_74451304, i, intBuffer5, intBuffer6);
                    return new C_21274231.C_94501902(
                        intBuffer.get(0),
                        intBuffer3.get(0),
                        -intBuffer2.get(0),
                        -intBuffer4.get(0),
                        intBuffer5.get(0) * this.f_63288419,
                        intBuffer6.get(0) * this.f_63288419,
                        i
                    );
                } else {
                    return null;
                }
            }
        }
    }

    public static STBTTFontinfo m_90736806(ByteBuffer byteBuffer) throws IOException {
        STBTTFontinfo sTBTTFontinfo = STBTTFontinfo.create();
        if (!STBTruetype.stbtt_InitFont(sTBTTFontinfo, byteBuffer)) {
            throw new IOException("Invalid ttf");
        } else {
            return sTBTTFontinfo;
        }
    }

    @Environment(EnvType.CLIENT)
    class C_94501902 implements RawGlyph {
        private final int f_60390082;
        private final int f_46280197;
        private final float f_75664621;
        private final float f_29247190;
        private final float f_44079827;
        private final int f_31514489;

        private C_94501902(int i, int j, int k, int l, float f, float g, int m) {
            this.f_60390082 = j - i;
            this.f_46280197 = k - l;
            this.f_44079827 = f / C_21274231.this.f_55580760;
            this.f_75664621 = (g + i + C_21274231.this.f_79538923) / C_21274231.this.f_55580760;
            this.f_29247190 = (C_21274231.this.f_50162620 - k + C_21274231.this.f_67253673) / C_21274231.this.f_55580760;
            this.f_31514489 = m;
        }

        @Override
        public int getPixelWidth() {
            return this.f_60390082;
        }

        @Override
        public int getPixelHeight() {
            return this.f_46280197;
        }

        @Override
        public float getOversample() {
            return C_21274231.this.f_55580760;
        }

        @Override
        public float getWidth() {
            return this.f_44079827;
        }

        @Override
        public float getBearingX() {
            return this.f_75664621;
        }

        @Override
        public float getBearingY() {
            return this.f_29247190;
        }

        @Override
        public void upload(int i, int j) {
            try (NativeImage nativeImage = new NativeImage(NativeImage.Format.LUMINANCE, this.f_60390082, this.f_46280197, false)) {
                nativeImage.copyFromFont(
                    C_21274231.this.f_74451304,
                    this.f_31514489,
                    this.f_60390082,
                    this.f_46280197,
                    C_21274231.this.f_63288419,
                    C_21274231.this.f_63288419,
                    C_21274231.this.f_79538923,
                    C_21274231.this.f_67253673,
                    0,
                    0
                );
                nativeImage.upload(0, i, j, 0, 0, this.f_60390082, this.f_46280197, false);
            }
        }

        @Override
        public boolean isColored() {
            return false;
        }
    }
}

