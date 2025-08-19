package net.minecraft.client.texture;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.GlyphMetrics;
import net.minecraft.client.font.GlyphProvider;
import net.minecraft.client.font.TextDrawable;
import net.minecraft.client.font.TextRenderLayerSet;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.info.BakedGlyph;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.text.Style;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class SpriteAtlasGlyphs {
    private static final float field_62130 = 8.0F;
    private static final float field_62131 = 8.0F;
    static final GlyphMetrics EMPTY_SPRITE_METRICS = GlyphMetrics.empty(8.0F);
    final SpriteAtlasTexture atlasTexture;
    final TextRenderLayerSet renderLayerSet;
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

    public GlyphProvider getGlyphProvider(Identifier id) {
        return this.cachedGlyphs.computeIfAbsent(id, this.computeSprite);
    }

    private GlyphProvider createFixedGlyphProvider(final Sprite sprite) {
        return new SpriteAtlasGlyphs.FixedGlyphProvider(
            new BakedGlyph() {
                @Override
                public GlyphMetrics glyph() {
                    return SpriteAtlasGlyphs.EMPTY_SPRITE_METRICS;
                }

                @Override
                public TextDrawable create(float x, float y, int color, int shadowColor, Style style, float boldOffset, float shadowOffset) {
                    return new SpriteAtlasGlyphs.Glyph(
                        SpriteAtlasGlyphs.this.renderLayerSet,
                        SpriteAtlasGlyphs.this.atlasTexture.getGlTextureView(),
                        sprite,
                        x,
                        y,
                        color,
                        shadowColor,
                        shadowOffset
                    );
                }
            }
        );
    }

    @Environment(EnvType.CLIENT)
    record FixedGlyphProvider(BakedGlyph glyph) implements GlyphProvider {
        @Override
        public BakedGlyph get(int codePoint) {
            return this.glyph;
        }

        @Override
        public BakedGlyph getObfuscated(Random random, int width) {
            return this.glyph;
        }
    }

    @Environment(EnvType.CLIENT)
    record Glyph(TextRenderLayerSet renderTypes, GpuTextureView textureView, Sprite sprite, float x, float y, int color, int shadowColor, float shadowOffset)
        implements TextDrawable {
        @Override
        public void render(Matrix4f matrix4f, VertexConsumer consumer, int LIGHT, boolean noDepth) {
            float f = 0.0F;
            if (this.shadowColor != 0) {
                this.draw(matrix4f, consumer, LIGHT, this.x + this.shadowOffset, this.y + this.shadowOffset, 0.0F, this.shadowColor);
                if (!noDepth) {
                    f += 0.03F;
                }
            }

            this.draw(matrix4f, consumer, LIGHT, this.x, this.y, f, this.color);
        }

        private void draw(Matrix4f matrix, VertexConsumer vertexConsumers, int light, float x, float y, float z, int color) {
            float f = x + this.getEffectiveMinX();
            float g = x + this.getEffectiveMaxX();
            float h = y + this.getEffectiveMinY();
            float i = y + this.getEffectiveMaxY();
            vertexConsumers.vertex(matrix, f, h, z).texture(this.sprite.getMinU(), this.sprite.getMinV()).color(color).light(light);
            vertexConsumers.vertex(matrix, f, i, z).texture(this.sprite.getMinU(), this.sprite.getMaxV()).color(color).light(light);
            vertexConsumers.vertex(matrix, g, i, z).texture(this.sprite.getMaxU(), this.sprite.getMaxV()).color(color).light(light);
            vertexConsumers.vertex(matrix, g, h, z).texture(this.sprite.getMaxU(), this.sprite.getMinV()).color(color).light(light);
        }

        @Override
        public RenderLayer getRenderLayer(TextRenderer.TextLayerType type) {
            return this.renderTypes.getRenderLayer(type);
        }

        @Override
        public RenderPipeline getPipeline() {
            return this.renderTypes.guiPipeline();
        }

        @Override
        public float getEffectiveMinX() {
            return 0.0F;
        }

        @Override
        public float getEffectiveMaxX() {
            return 8.0F;
        }

        @Override
        public float getEffectiveMinY() {
            return -1.0F;
        }

        @Override
        public float getEffectiveMaxY() {
            return 7.0F;
        }
    }
}

