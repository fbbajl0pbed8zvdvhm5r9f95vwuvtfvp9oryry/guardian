package com.mojang.blaze3d.font;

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
public class TrueTypeGlyphProvider implements GlyphProvider {
    private static final Logger LOGGER = LogManager.getLogger();
    private final STBTTFontinfo font;
    private final float oversample;
    private final CharSet skip = new CharArraySet();
    private final float shiftX;
    private final float shiftY;
    private final float pointScale;
    private final float ascent;

    public TrueTypeGlyphProvider(STBTTFontinfo sTBTTFontinfo, float f, float g, float h, float i, String string) {
        this.font = sTBTTFontinfo;
        this.oversample = g;
        string.chars().forEach((ix) -> {
            this.skip.add((char)(ix & '\uffff'));
        });
        this.shiftX = h * g;
        this.shiftY = i * g;
        this.pointScale = STBTruetype.stbtt_ScaleForPixelHeight(sTBTTFontinfo, f * g);
        MemoryStack memoryStack = MemoryStack.stackPush();
        Throwable var8 = null;

        try {
            IntBuffer intBuffer = memoryStack.mallocInt(1);
            IntBuffer intBuffer2 = memoryStack.mallocInt(1);
            IntBuffer intBuffer3 = memoryStack.mallocInt(1);
            STBTruetype.stbtt_GetFontVMetrics(sTBTTFontinfo, intBuffer, intBuffer2, intBuffer3);
            this.ascent = (float)intBuffer.get(0) * this.pointScale;
        } catch (Throwable var19) {
            var8 = var19;
            throw var19;
        } finally {
            if (memoryStack != null) {
                if (var8 != null) {
                    try {
                        memoryStack.close();
                    } catch (Throwable var18) {
                        var8.addSuppressed(var18);
                    }
                } else {
                    memoryStack.close();
                }
            }

        }

    }

    @Nullable
    public Glyph getGlyph(char c) {
        if (this.skip.contains(c)) {
            return null;
        } else {
            MemoryStack memoryStack = MemoryStack.stackPush();
            Throwable var3 = null;

            Glyph var13;
            try {
                IntBuffer intBuffer = memoryStack.mallocInt(1);
                IntBuffer intBuffer2 = memoryStack.mallocInt(1);
                IntBuffer intBuffer3 = memoryStack.mallocInt(1);
                IntBuffer intBuffer4 = memoryStack.mallocInt(1);
                int i = STBTruetype.stbtt_FindGlyphIndex(this.font, c);
                if (i == 0) {
                    Object var26 = null;
                    return (Glyph)var26;
                }

                STBTruetype.stbtt_GetGlyphBitmapBoxSubpixel(this.font, i, this.pointScale, this.pointScale, this.shiftX, this.shiftY, intBuffer, intBuffer2, intBuffer3, intBuffer4);
                int j = intBuffer3.get(0) - intBuffer.get(0);
                int k = intBuffer4.get(0) - intBuffer2.get(0);
                IntBuffer intBuffer5;
                if (j == 0 || k == 0) {
                    intBuffer5 = null;
                    return intBuffer5;
                }

                intBuffer5 = memoryStack.mallocInt(1);
                IntBuffer intBuffer6 = memoryStack.mallocInt(1);
                STBTruetype.stbtt_GetGlyphHMetrics(this.font, i, intBuffer5, intBuffer6);
                var13 = new Glyph(intBuffer.get(0), intBuffer3.get(0), -intBuffer2.get(0), -intBuffer4.get(0), (float)intBuffer5.get(0) * this.pointScale, (float)intBuffer6.get(0) * this.pointScale, i);
            } catch (Throwable var24) {
                var3 = var24;
                throw var24;
            } finally {
                if (memoryStack != null) {
                    if (var3 != null) {
                        try {
                            memoryStack.close();
                        } catch (Throwable var23) {
                            var3.addSuppressed(var23);
                        }
                    } else {
                        memoryStack.close();
                    }
                }

            }

            return var13;
        }
    }

    public static STBTTFontinfo getStbttFontinfo(ByteBuffer byteBuffer) throws IOException {
        STBTTFontinfo sTBTTFontinfo = STBTTFontinfo.create();
        if (!STBTruetype.stbtt_InitFont(sTBTTFontinfo, byteBuffer)) {
            throw new IOException("Invalid ttf");
        } else {
            return sTBTTFontinfo;
        }
    }

    @Environment(EnvType.CLIENT)
    class Glyph implements RawGlyph {
        private final int width;
        private final int height;
        private final float bearingX;
        private final float bearingY;
        private final float advance;
        private final int index;

        private Glyph(int i, int j, int k, int l, float f, float g, int m) {
            this.width = j - i;
            this.height = k - l;
            this.advance = f / TrueTypeGlyphProvider.this.oversample;
            this.bearingX = (g + (float)i + TrueTypeGlyphProvider.this.shiftX) / TrueTypeGlyphProvider.this.oversample;
            this.bearingY = (TrueTypeGlyphProvider.this.ascent - (float)k + TrueTypeGlyphProvider.this.shiftY) / TrueTypeGlyphProvider.this.oversample;
            this.index = m;
        }

        public int getPixelWidth() {
            return this.width;
        }

        public int getPixelHeight() {
            return this.height;
        }

        public float getOversample() {
            return TrueTypeGlyphProvider.this.oversample;
        }

        public float getAdvance() {
            return this.advance;
        }

        public float getBearingX() {
            return this.bearingX;
        }

        public float getBearingY() {
            return this.bearingY;
        }

        public void upload(int i, int j) {
            NativeImage nativeImage = new NativeImage(NativeImage.Format.LUMINANCE, this.width, this.height, false);
            Throwable var4 = null;

            try {
                nativeImage.copyFromFont(TrueTypeGlyphProvider.this.font, this.index, this.width, this.height, TrueTypeGlyphProvider.this.pointScale, TrueTypeGlyphProvider.this.pointScale, TrueTypeGlyphProvider.this.shiftX, TrueTypeGlyphProvider.this.shiftY, 0, 0);
                nativeImage.upload(0, i, j, 0, 0, this.width, this.height, false);
            } catch (Throwable var13) {
                var4 = var13;
                throw var13;
            } finally {
                if (nativeImage != null) {
                    if (var4 != null) {
                        try {
                            nativeImage.close();
                        } catch (Throwable var12) {
                            var4.addSuppressed(var12);
                        }
                    } else {
                        nativeImage.close();
                    }
                }

            }

        }

        public boolean isColored() {
            return false;
        }
    }
}

