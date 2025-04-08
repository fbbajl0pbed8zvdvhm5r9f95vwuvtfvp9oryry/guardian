package net.minecraft.client.gui.render.state;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.BakedGlyph;
import net.minecraft.client.font.TextRenderer;

@Environment(EnvType.CLIENT)
public record TextRenderState(
    boolean drawShadow,
    int color,
    int backgroundColor,
    TextRenderer.TextLayerType mode,
    int packedLightCoords,
    List<BakedGlyph.DrawnGlyph> glyphInstances,
    @Nullable List<BakedGlyph.Rectangle> effects,
    int lineHeight,
    BakedGlyph whiteGlyph,
    float endX
) {
}

