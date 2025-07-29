package net.minecraft.client.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.font.glyphs.BakeableGlyph;
import net.minecraft.util.RandomSource;

@Environment(EnvType.CLIENT)
public interface GlyphSource {
    BakeableGlyph getGlyph(int i);

    BakeableGlyph getRandomGlyph(RandomSource randomSource, int i);
}

