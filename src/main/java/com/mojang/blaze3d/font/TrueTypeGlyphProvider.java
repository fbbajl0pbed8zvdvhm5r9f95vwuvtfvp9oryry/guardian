package com.mojang.blaze3d.font;

import com.mojang.blaze3d.platform.NativeImage;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import it.unimi.dsi.fastutil.ints.IntCollection;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.stb.STBTTFontinfo;
import org.lwjgl.stb.STBTruetype;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class TrueTypeGlyphProvider implements GlyphProvider {
    private final ByteBuffer fontMemory;
    private final STBTTFontinfo font;
    private final float oversample;
    private final IntSet skip = new IntArraySet();
    private final float shiftX;
    private final float shiftY;
    private final float pointScale;
    private final float ascent;

    public TrueTypeGlyphProvider(ByteBuffer byteBuffer, STBTTFontinfo sTBTTFontinfo, float f, float g, float h, float i, String string) {
        this.fontMemory = byteBuffer;
        this.font = sTBTTFontinfo;
        this.oversample = g;
        IntStream var10000 = string.codePoints();
        IntSet var10001 = this.skip;
        var10000.forEach(var10001::add);
        this.shiftX = h * g;
        this.shiftY = i * g;
        this.pointScale = STBTruetype.stbtt_ScaleForPixelHeight(sTBTTFontinfo, f * g);
        MemoryStack memoryStack = MemoryStack.stackPush();
        Throwable var9 = null;

        try {
            IntBuffer intBuffer = memoryStack.mallocInt(1);
            IntBuffer intBuffer2 = memoryStack.mallocInt(1);
            IntBuffer intBuffer3 = memoryStack.mallocInt(1);
            STBTruetype.stbtt_GetFontVMetrics(sTBTTFontinfo, intBuffer, intBuffer2, intBuffer3);
            this.ascent = (float)intBuffer.get(0) * this.pointScale;
        } catch (Throwable var20) {
            var9 = var20;
            throw var20;
        } finally {
            if (memoryStack != null) {
                if (var9 != null) {
                    try {
                        memoryStack.close();
                    } catch (Throwable var19) {
                        var9.addSuppressed(var19);
                    }
                } else {
                    memoryStack.close();
                }
            }

        }

    }

    @Nullable
    public Glyph getGlyph(int i) {
        if (this.skip.contains(i)) {
            return null;
        } else {
            MemoryStack memoryStack = MemoryStack.stackPush();
            Throwable var3 = null;

            Object var9;
            try {
                IntBuffer intBuffer = memoryStack.mallocInt(1);
                IntBuffer intBuffer2 = memoryStack.mallocInt(1);
                IntBuffer intBuffer3 = memoryStack.mallocInt(1);
                IntBuffer intBuffer4 = memoryStack.mallocInt(1);
                int j = STBTruetype.stbtt_FindGlyphIndex(this.font, i);
                if (j != 0) {
                    STBTruetype.stbtt_GetGlyphBitmapBoxSubpixel(this.font, j, this.pointScale, this.pointScale, this.shiftX, this.shiftY, intBuffer, intBuffer2, intBuffer3, intBuffer4);
                    int k = intBuffer3.get(0) - intBuffer.get(0);
                    int l = intBuffer4.get(0) - intBuffer2.get(0);
                    IntBuffer intBuffer5;
                    if (k != 0 && l != 0) {
                        intBuffer5 = memoryStack.mallocInt(1);
                        IntBuffer intBuffer6 = memoryStack.mallocInt(1);
                        STBTruetype.stbtt_GetGlyphHMetrics(this.font, j, intBuffer5, intBuffer6);
                        Glyph var13 = new Glyph(intBuffer.get(0), intBuffer3.get(0), -intBuffer2.get(0), -intBuffer4.get(0), (float)intBuffer5.get(0) * this.pointScale, (float)intBuffer6.get(0) * this.pointScale, j);
                        return var13;
                    }

                    intBuffer5 = null;
                    return intBuffer5;
                }

                var9 = null;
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

            return (Glyph)var9;
        }
    }

    public void close() {
        this.font.free();
        MemoryUtil.memFree((Buffer)this.fontMemory);
    }

    public IntSet getSupportedGlyphs() {
        return (IntSet)IntStream.range(0, 65535).filter((i) -> {
            return !this.skip.contains(i);
        }).collect(IntOpenHashSet::new, IntCollection::add, IntCollection::addAll);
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
            nativeImage.copyFromFont(TrueTypeGlyphProvider.this.font, this.index, this.width, this.height, TrueTypeGlyphProvider.this.pointScale, TrueTypeGlyphProvider.this.pointScale, TrueTypeGlyphProvider.this.shiftX, TrueTypeGlyphProvider.this.shiftY, 0, 0);
            nativeImage.upload(0, i, j, 0, 0, this.width, this.height, false, true);
        }

        public boolean isColored() {
            return false;
        }
    }
}

