package net.minecraft.client.gui.render.state;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;

@Environment(EnvType.CLIENT)
public record TextRenderState(
    boolean drawShadow,
    int color,
    int backgroundColor,
    Font.DisplayMode mode,
    int packedLightCoords,
    List<BakedGlyph.GlyphInstance> glyphInstances,
    @Nullable List<BakedGlyph.Effect> effects,
    int lineHeight,
    BakedGlyph whiteGlyph,
    float endX
) {
}

