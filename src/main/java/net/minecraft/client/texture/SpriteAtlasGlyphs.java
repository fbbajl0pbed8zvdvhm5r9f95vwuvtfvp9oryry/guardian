package net.minecraft.client.texture;

import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.Glyph;
import net.minecraft.client.font.GlyphProvider;
import net.minecraft.client.font.OnceBakedGlyph;
import net.minecraft.client.font.TextRenderLayerSet;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;

@Environment(EnvType.CLIENT)
public class SpriteAtlasGlyphs {
    private final SpriteAtlasTexture atlasTexture;
    private final TextRenderLayerSet renderLayerSet;
    private final GlyphProvider missingGlyphProvider;
    private final Map<Identifier, GlyphProvider> cachedGlyphs = new HashMap<>();
    private final Function<Identifier, GlyphProvider> computeSprite;

    public SpriteAtlasGlyphs(SpriteAtlasTexture atlasTexture) {
        this.atlasTexture = atlasTexture;
        this.renderLayerSet = TextRenderLayerSet.of(atlasTexture.getId());
        Sprite sprite = atlasTexture.getMissingSprite();
        this.missingGlyphProvider = this.createFixedGlyphProvider(sprite);
        this.computeSprite = id -> {
            Sprite sprite2 = atlasTexture.getSprite(id);
            return sprite2 == sprite ? this.missingGlyphProvider : this.createFixedGlyphProvider(sprite2);
        };
    }

    private GlyphProvider createFixedGlyphProvider(Sprite sprite) {
        GpuTextureView gpuTextureView = this.atlasTexture.getGlTextureView();
        return new SpriteAtlasGlyphs.FixedGlyphProvider(
            new SpriteAtlasGlyphs.BakedGlyph(SpriteAtlasGlyphs.BakedGlyph.createBakedGlyph(this.renderLayerSet, gpuTextureView, sprite))
        );
    }

    public GlyphProvider getGlyphProvider(Identifier id) {
        return this.cachedGlyphs.computeIfAbsent(id, this.computeSprite);
    }

    @Environment(EnvType.CLIENT)
    record BakedGlyph(net.minecraft.client.font.BakedGlyph bakedGlyph) implements OnceBakedGlyph {
        public static final float ADVANCE = 8.0F;
        public static final float MAX_X = 8.0F;
        /**
         * A stub implementation for {@link Glyph}, which only requires the glyph's advance.
         */
        public static final Glyph glyph = () -> 8.0F;

        static net.minecraft.client.font.BakedGlyph createBakedGlyph(TextRenderLayerSet renderLayerSet, GpuTextureView textureView, Sprite sprite) {
            return new net.minecraft.client.font.BakedGlyph(
                renderLayerSet, textureView, sprite.getMinU(), sprite.getMaxU(), sprite.getMinV(), sprite.getMaxV(), 0.0F, 8.0F, -1.0F, 7.0F
            );
        }

        @Override
        public Glyph glyph() {
            return glyph;
        }
    }

    @Environment(EnvType.CLIENT)
    record FixedGlyphProvider(OnceBakedGlyph glyph) implements GlyphProvider {
        @Override
        public OnceBakedGlyph get(int codePoint) {
            return this.glyph;
        }

        @Override
        public OnceBakedGlyph getObfuscated(Random random, int width) {
            return this.glyph;
        }
    }
}

