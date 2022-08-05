package com.mojang.blaze3d.font;

import it.unimi.dsi.fastutil.ints.IntSet;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface GlyphProvider extends AutoCloseable {
    @Override
    default void close() {
    }

    @Nullable
    default GlyphInfo getGlyph(int character) {
        return null;
    }

    IntSet getSupportedGlyphs();
}

