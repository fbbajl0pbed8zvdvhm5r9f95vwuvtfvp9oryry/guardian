package net.minecraft.client.gui.font;

import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.client.gui.font.glyphs.BakeableGlyph;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

@Environment(EnvType.CLIENT)
public class AtlasGlyphProvider {
    private final TextureAtlas atlas;
    private final GlyphRenderTypes renderTypes;
    private final GlyphSource missingWrapper;
    private final Map<ResourceLocation, GlyphSource> wrapperCache = new HashMap<>();
    private final Function<ResourceLocation, GlyphSource> spriteResolver;

    public AtlasGlyphProvider(TextureAtlas textureAtlas) {
        this.atlas = textureAtlas;
        this.renderTypes = GlyphRenderTypes.createForColorTexture(textureAtlas.location());
        TextureAtlasSprite textureAtlasSprite = textureAtlas.missingSprite();
        this.missingWrapper = this.createSprite(textureAtlasSprite);
        this.spriteResolver = resourceLocation -> {
            TextureAtlasSprite textureAtlasSprite2 = textureAtlas.getSprite(resourceLocation);
            return textureAtlasSprite2 == textureAtlasSprite ? this.missingWrapper : this.createSprite(textureAtlasSprite2);
        };
    }

    private GlyphSource createSprite(TextureAtlasSprite textureAtlasSprite) {
        GpuTextureView gpuTextureView = this.atlas.getTextureView();
        return new AtlasGlyphProvider.SingleSpriteSource(
            new AtlasGlyphProvider.SpriteWrapper(AtlasGlyphProvider.SpriteWrapper.wrapSprite(this.renderTypes, gpuTextureView, textureAtlasSprite))
        );
    }

    public GlyphSource sourceForSprite(ResourceLocation resourceLocation) {
        return this.wrapperCache.computeIfAbsent(resourceLocation, this.spriteResolver);
    }

    @Environment(EnvType.CLIENT)
    record SingleSpriteSource(BakeableGlyph glyph) implements GlyphSource {
        @Override
        public BakeableGlyph getGlyph(int i) {
            return this.glyph;
        }

        @Override
        public BakeableGlyph getRandomGlyph(RandomSource randomSource, int i) {
            return this.glyph;
        }
    }

    @Environment(EnvType.CLIENT)
    record SpriteWrapper(BakedGlyph baked) implements BakeableGlyph {
        public static final float WIDTH = 8.0F;
        public static final float HEIGHT = 8.0F;
        public static final GlyphInfo GLYPH_INFO = () -> 8.0F;

        static BakedGlyph wrapSprite(GlyphRenderTypes glyphRenderTypes, GpuTextureView gpuTextureView, TextureAtlasSprite textureAtlasSprite) {
            return new BakedGlyph(
                glyphRenderTypes,
                gpuTextureView,
                textureAtlasSprite.getU0(),
                textureAtlasSprite.getU1(),
                textureAtlasSprite.getV0(),
                textureAtlasSprite.getV1(),
                0.0F,
                8.0F,
                -1.0F,
                7.0F
            );
        }

        @Override
        public GlyphInfo info() {
            return GLYPH_INFO;
        }
    }
}

