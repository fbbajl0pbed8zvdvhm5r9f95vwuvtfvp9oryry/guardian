package com.mojang.blaze3d.font;

import com.mojang.blaze3d.platform.NativeImage;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import it.unimi.dsi.fastutil.ints.IntCollection;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import org.lwjgl.stb.STBTTFontinfo;
import org.lwjgl.stb.STBTruetype;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class TrueTypeGlyphProvider implements GlyphProvider {
    private final ByteBuffer fontMemory;
    final STBTTFontinfo font;
    final float oversample;
    private final IntSet skip = new IntArraySet();
    final float shiftX;
    final float shiftY;
    final float pointScale;
    final float ascent;

    public TrueTypeGlyphProvider(ByteBuffer byteBuffer, STBTTFontinfo sTBTTFontinfo, float f, float g, float h, float i, String string) {
        this.fontMemory = byteBuffer;
        this.font = sTBTTFontinfo;
        this.oversample = g;
        IntStream var10000 = string.codePoints();
        IntSet var10001 = this.skip;
        Objects.requireNonNull(var10001);
        var10000.forEach(var10001::add);
        this.shiftX = h * g;
        this.shiftY = i * g;
        this.pointScale = STBTruetype.stbtt_ScaleForPixelHeight(sTBTTFontinfo, f * g);
        MemoryStack memoryStack = MemoryStack.stackPush();

        try {
            IntBuffer intBuffer = memoryStack.mallocInt(1);
            IntBuffer intBuffer2 = memoryStack.mallocInt(1);
            IntBuffer intBuffer3 = memoryStack.mallocInt(1);
            STBTruetype.stbtt_GetFontVMetrics(sTBTTFontinfo, intBuffer, intBuffer2, intBuffer3);
            this.ascent = (float)intBuffer.get(0) * this.pointScale;
        } catch (Throwable var13) {
            if (memoryStack != null) {
                try {
                    memoryStack.close();
                } catch (Throwable var12) {
                    var13.addSuppressed(var12);
                }
            }

            throw var13;
        }

        if (memoryStack != null) {
            memoryStack.close();
        }

    }

    @Nullable
    public GlyphInfo getGlyph(int i) {
        if (this.skip.contains(i)) {
            return null;
        } else {
            MemoryStack memoryStack = MemoryStack.stackPush();

            IntBuffer intBuffer;
            label61: {
                Glyph var16;
                label62: {
                    GlyphInfo.SpaceGlyphInfo var13;
                    try {
                        int j = STBTruetype.stbtt_FindGlyphIndex(this.font, i);
                        if (j == 0) {
                            intBuffer = null;
                            break label61;
                        }

                        intBuffer = memoryStack.mallocInt(1);
                        IntBuffer intBuffer2 = memoryStack.mallocInt(1);
                        IntBuffer intBuffer3 = memoryStack.mallocInt(1);
                        IntBuffer intBuffer4 = memoryStack.mallocInt(1);
                        IntBuffer intBuffer5 = memoryStack.mallocInt(1);
                        IntBuffer intBuffer6 = memoryStack.mallocInt(1);
                        STBTruetype.stbtt_GetGlyphHMetrics(this.font, j, intBuffer5, intBuffer6);
                        STBTruetype.stbtt_GetGlyphBitmapBoxSubpixel(this.font, j, this.pointScale, this.pointScale, this.shiftX, this.shiftY, intBuffer, intBuffer2, intBuffer3, intBuffer4);
                        float f = (float)intBuffer5.get(0) * this.pointScale;
                        int k = intBuffer3.get(0) - intBuffer.get(0);
                        int l = intBuffer4.get(0) - intBuffer2.get(0);
                        if (k > 0 && l > 0) {
                            var16 = new Glyph(intBuffer.get(0), intBuffer3.get(0), -intBuffer2.get(0), -intBuffer4.get(0), f, (float)intBuffer6.get(0) * this.pointScale, j);
                            break label62;
                        }

                        var13 = () -> {
                            return f / this.oversample;
                        };
                    } catch (Throwable var15) {
                        if (memoryStack != null) {
                            try {
                                memoryStack.close();
                            } catch (Throwable var14) {
                                var15.addSuppressed(var14);
                            }
                        }

                        throw var15;
                    }

                    if (memoryStack != null) {
                        memoryStack.close();
                    }

                    return var13;
                }

                if (memoryStack != null) {
                    memoryStack.close();
                }

                return var16;
            }

            if (memoryStack != null) {
                memoryStack.close();
            }

            return intBuffer;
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
    private class Glyph implements GlyphInfo {
        final int width;
        final int height;
        final float bearingX;
        final float bearingY;
        private final float advance;
        final int index;

        Glyph(int i, int j, int k, int l, float f, float g, int m) {
            this.width = j - i;
            this.height = k - l;
            this.advance = f / TrueTypeGlyphProvider.this.oversample;
            this.bearingX = (g + (float)i + TrueTypeGlyphProvider.this.shiftX) / TrueTypeGlyphProvider.this.oversample;
            this.bearingY = (TrueTypeGlyphProvider.this.ascent - (float)k + TrueTypeGlyphProvider.this.shiftY) / TrueTypeGlyphProvider.this.oversample;
            this.index = m;
        }

        public float getAdvance() {
            return this.advance;
        }

        public BakedGlyph bake(Function<SheetGlyphInfo, BakedGlyph> function) {
            return (BakedGlyph)function.apply(new SheetGlyphInfo() {
                public int getPixelWidth() {
                    return Glyph.this.width;
                }

                public int getPixelHeight() {
                    return Glyph.this.height;
                }

                public float getOversample() {
                    return TrueTypeGlyphProvider.this.oversample;
                }

                public float getBearingX() {
                    return Glyph.this.bearingX;
                }

                public float getBearingY() {
                    return Glyph.this.bearingY;
                }

                public void upload(int i, int j) {
                    NativeImage nativeImage = new NativeImage(NativeImage.Format.LUMINANCE, Glyph.this.width, Glyph.this.height, false);
                    nativeImage.copyFromFont(TrueTypeGlyphProvider.this.font, Glyph.this.index, Glyph.this.width, Glyph.this.height, TrueTypeGlyphProvider.this.pointScale, TrueTypeGlyphProvider.this.pointScale, TrueTypeGlyphProvider.this.shiftX, TrueTypeGlyphProvider.this.shiftY, 0, 0);
                    nativeImage.upload(0, i, j, 0, 0, Glyph.this.width, Glyph.this.height, false, true);
                }

                public boolean isColored() {
                    return false;
                }
            });
        }
    }
}

