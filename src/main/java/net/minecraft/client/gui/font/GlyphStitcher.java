package net.minecraft.client.gui.font;

import com.mojang.blaze3d.font.SheetGlyphInfo;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class GlyphStitcher implements AutoCloseable {
    private final TextureManager textureManager;
    private final ResourceLocation texturePrefix;
    private final List<FontTexture> textures = new ArrayList<>();

    public GlyphStitcher(TextureManager textureManager, ResourceLocation resourceLocation) {
        this.textureManager = textureManager;
        this.texturePrefix = resourceLocation;
    }

    public void reset() {
        int i = this.textures.size();
        this.textures.clear();

        for (int j = 0; j < i; j++) {
            this.textureManager.release(this.textureName(j));
        }
    }

    @Override
    public void close() {
        this.reset();
    }

    @Nullable
    public BakedGlyph stitch(SheetGlyphInfo sheetGlyphInfo) {
        for (FontTexture fontTexture : this.textures) {
            BakedGlyph bakedGlyph = fontTexture.add(sheetGlyphInfo);
            if (bakedGlyph != null) {
                return bakedGlyph;
            }
        }

        int i = this.textures.size();
        ResourceLocation resourceLocation = this.textureName(i);
        boolean bl = sheetGlyphInfo.isColored();
        GlyphRenderTypes glyphRenderTypes = bl
            ? GlyphRenderTypes.createForColorTexture(resourceLocation)
            : GlyphRenderTypes.createForIntensityTexture(resourceLocation);
        FontTexture fontTexture2 = new FontTexture(resourceLocation::toString, glyphRenderTypes, bl);
        this.textures.add(fontTexture2);
        this.textureManager.register(resourceLocation, fontTexture2);
        return fontTexture2.add(sheetGlyphInfo);
    }

    private ResourceLocation textureName(int i) {
        return this.texturePrefix.withSuffix("/" + i);
    }
}

