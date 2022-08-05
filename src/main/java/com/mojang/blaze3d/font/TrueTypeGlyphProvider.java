package com.mojang.blaze3d.font;

import com.mojang.blaze3d.platform.NativeImage;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import it.unimi.dsi.fastutil.ints.IntCollection;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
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

    public TrueTypeGlyphProvider(ByteBuffer fontMemory, STBTTFontinfo font, float height, float oversample, float shiftX, float shiftY, String skip) {
        this.fontMemory = fontMemory;
        this.font = font;
        this.oversample = oversample;
        skip.codePoints().forEach(this.skip::add);
        this.shiftX = shiftX * oversample;
        this.shiftY = shiftY * oversample;
        this.pointScale = STBTruetype.stbtt_ScaleForPixelHeight(font, height * oversample);

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            IntBuffer intBuffer = memoryStack.mallocInt(1);
            IntBuffer intBuffer2 = memoryStack.mallocInt(1);
            IntBuffer intBuffer3 = memoryStack.mallocInt(1);
            STBTruetype.stbtt_GetFontVMetrics(font, intBuffer, intBuffer2, intBuffer3);
            this.ascent = intBuffer.get(0) * this.pointScale;
        }
    }

    @Nullable
    @Override
    public GlyphInfo getGlyph(int character) {
        if (this.skip.contains(character)) {
            return null;
        }

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            int i = STBTruetype.stbtt_FindGlyphIndex(this.font, character);
            if (i == 0) {
                return null;
            }

            IntBuffer intBuffer = memoryStack.mallocInt(1);
            IntBuffer intBuffer2 = memoryStack.mallocInt(1);
            IntBuffer intBuffer3 = memoryStack.mallocInt(1);
            IntBuffer intBuffer4 = memoryStack.mallocInt(1);
            IntBuffer intBuffer5 = memoryStack.mallocInt(1);
            IntBuffer intBuffer6 = memoryStack.mallocInt(1);
            STBTruetype.stbtt_GetGlyphHMetrics(this.font, i, intBuffer5, intBuffer6);
            STBTruetype.stbtt_GetGlyphBitmapBoxSubpixel(
                this.font, i, this.pointScale, this.pointScale, this.shiftX, this.shiftY, intBuffer, intBuffer2, intBuffer3, intBuffer4
            );
            float f = intBuffer5.get(0) * this.pointScale;
            int j = intBuffer3.get(0) - intBuffer.get(0);
            int k = intBuffer4.get(0) - intBuffer2.get(0);
            return j > 0 && k > 0
                ? new TrueTypeGlyphProvider.Glyph(
                    intBuffer.get(0), intBuffer3.get(0), -intBuffer2.get(0), -intBuffer4.get(0), f, intBuffer6.get(0) * this.pointScale, i
                )
                : () -> f / this.oversample;
        }
    }

    @Override
    public void close() {
        this.font.free();
        MemoryUtil.memFree(this.fontMemory);
    }

    @Override
    public IntSet getSupportedGlyphs() {
        return IntStream.range(0, 65535)
            .filter(codePoint -> !this.skip.contains(codePoint))
            .collect(IntOpenHashSet::new, IntCollection::add, IntCollection::addAll);
    }

    @Environment(EnvType.CLIENT)
    class Glyph implements GlyphInfo {
        final int width;
        final int height;
        final float bearingX;
        final float bearingY;
        private final float advance;
        final int index;

        Glyph(int minWidth, int maxWidth, int minHeight, int maxHeight, float advance, float bearingX, int index) {
            this.width = maxWidth - minWidth;
            this.height = minHeight - maxHeight;
            this.advance = advance / TrueTypeGlyphProvider.this.oversample;
            this.bearingX = (bearingX + minWidth + TrueTypeGlyphProvider.this.shiftX) / TrueTypeGlyphProvider.this.oversample;
            this.bearingY = (TrueTypeGlyphProvider.this.ascent - minHeight + TrueTypeGlyphProvider.this.shiftY) / TrueTypeGlyphProvider.this.oversample;
            this.index = index;
        }

        @Override
        public float getAdvance() {
            return this.advance;
        }

        @Override
        public BakedGlyph bake(Function<SheetGlyphInfo, BakedGlyph> function) {
            return function.apply(
                new SheetGlyphInfo() {
                    @Override
                    public int getPixelWidth() {
                        return Glyph.this.width;
                    }

                    @Override
                    public int getPixelHeight() {
                        return Glyph.this.height;
                    }

                    @Override
                    public float getOversample() {
                        return TrueTypeGlyphProvider.this.oversample;
                    }

                    @Override
                    public float getBearingX() {
                        return Glyph.this.bearingX;
                    }

                    @Override
                    public float getBearingY() {
                        return Glyph.this.bearingY;
                    }

                    @Override
                    public void upload(int xOffset, int yOffset) {
                        NativeImage nativeImage = new NativeImage(NativeImage.Format.LUMINANCE, Glyph.this.width, Glyph.this.height, false);
                        nativeImage.copyFromFont(
                            TrueTypeGlyphProvider.this.font,
                            Glyph.this.index,
                            Glyph.this.width,
                            Glyph.this.height,
                            TrueTypeGlyphProvider.this.pointScale,
                            TrueTypeGlyphProvider.this.pointScale,
                            TrueTypeGlyphProvider.this.shiftX,
                            TrueTypeGlyphProvider.this.shiftY,
                            0,
                            0
                        );
                        nativeImage.upload(0, xOffset, yOffset, 0, 0, Glyph.this.width, Glyph.this.height, false, true);
                    }

                    @Override
                    public boolean isColored() {
                        return false;
                    }
                }
            );
        }
    }
}

