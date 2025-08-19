package net.minecraft.client.font;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface Glyph {
    GlyphMetrics getMetrics();

    net.minecraft.client.info.BakedGlyph bake(Glyph.AbstractGlyphBaker abstractGlyphBaker);

    @Environment(EnvType.CLIENT)
    interface AbstractGlyphBaker {
        net.minecraft.client.info.BakedGlyph bake(GlyphMetrics metrics, UploadableGlyph renderable);

        net.minecraft.client.info.BakedGlyph getBlankGlyph();
    }
}

