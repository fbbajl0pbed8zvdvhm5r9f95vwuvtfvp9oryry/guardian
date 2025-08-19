package net.minecraft.client.font;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Style;

@Environment(EnvType.CLIENT)
public class EmptyGlyph implements Glyph {
    final GlyphMetrics glyph;

    public EmptyGlyph(float advance) {
        this.glyph = GlyphMetrics.empty(advance);
    }

    @Override
    public GlyphMetrics getMetrics() {
        return this.glyph;
    }

    @Override
    public net.minecraft.client.info.BakedGlyph bake(Glyph.AbstractGlyphBaker abstractGlyphBaker) {
        return new net.minecraft.client.info.BakedGlyph() {
            @Override
            public GlyphMetrics glyph() {
                return EmptyGlyph.this.glyph;
            }

            @Nullable
            @Override
            public TextDrawable create(float x, float y, int color, int shadowColor, Style style, float boldOffset, float shadowOffset) {
                return null;
            }
        };
    }
}

