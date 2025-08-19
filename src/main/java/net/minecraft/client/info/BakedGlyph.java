package net.minecraft.client.info;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.GlyphMetrics;
import net.minecraft.client.font.TextDrawable;
import net.minecraft.text.Style;

@Environment(EnvType.CLIENT)
public interface BakedGlyph {
    GlyphMetrics glyph();

    @Nullable
    TextDrawable create(float x, float y, int color, int shadowColor, Style style, float boldOffset, float shadowOffset);
}

