package net.minecraft.client.texture;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11767;
import net.minecraft.class_11768;
import net.minecraft.client.font.Glyph;
import net.minecraft.client.font.GlyphProvider;
import net.minecraft.client.font.TextRenderLayerSet;
import net.minecraft.client.font.TextRenderer;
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
    static final Glyph field_62132 = Glyph.method_73329(8.0F);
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
            new class_11768() {
                @Override
                public Glyph method_73398() {
                    return SpriteAtlasGlyphs.field_62132;
                }

                @Override
                public class_11767 method_73399(float f, float g, int i, int j, Style style, float h, float k) {
                    return new SpriteAtlasGlyphs.class_11765(
                        SpriteAtlasGlyphs.this.renderLayerSet, SpriteAtlasGlyphs.this.atlasTexture.getGlTextureView(), sprite, f, g, i, j, k
                    );
                }
            }
        );
    }

    @Environment(EnvType.CLIENT)
    record FixedGlyphProvider(class_11768 glyph) implements GlyphProvider {
        @Override
        public class_11768 get(int codePoint) {
            return this.glyph;
        }

        @Override
        public class_11768 getObfuscated(Random random, int width) {
            return this.glyph;
        }
    }

    @Environment(EnvType.CLIENT)
    record class_11765(
        TextRenderLayerSet renderTypes, GpuTextureView textureView, Sprite sprite, float x, float y, int color, int shadowColor, float shadowOffset
    ) implements class_11767 {
        @Override
        public void method_73403(Matrix4f matrix4f, VertexConsumer vertexConsumer, int i, boolean bl) {
            float f = 0.0F;
            if (this.shadowColor != 0) {
                this.method_73402(matrix4f, vertexConsumer, i, this.x + this.shadowOffset, this.y + this.shadowOffset, 0.0F, this.shadowColor);
                if (!bl) {
                    f += 0.03F;
                }
            }

            this.method_73402(matrix4f, vertexConsumer, i, this.x, this.y, f, this.color);
        }

        private void method_73402(Matrix4f matrix4f, VertexConsumer vertexConsumer, int i, float f, float g, float h, int j) {
            float k = f + this.getEffectiveMinX();
            float l = f + this.getEffectiveMaxX();
            float m = g + this.getEffectiveMinY();
            float n = g + this.getEffectiveMaxY();
            vertexConsumer.vertex(matrix4f, k, m, h).texture(this.sprite.getMinU(), this.sprite.getMinV()).color(j).light(i);
            vertexConsumer.vertex(matrix4f, k, n, h).texture(this.sprite.getMinU(), this.sprite.getMaxV()).color(j).light(i);
            vertexConsumer.vertex(matrix4f, l, n, h).texture(this.sprite.getMaxU(), this.sprite.getMaxV()).color(j).light(i);
            vertexConsumer.vertex(matrix4f, l, m, h).texture(this.sprite.getMaxU(), this.sprite.getMinV()).color(j).light(i);
        }

        @Override
        public RenderLayer method_73401(TextRenderer.TextLayerType textLayerType) {
            return this.renderTypes.getRenderLayer(textLayerType);
        }

        @Override
        public RenderPipeline method_73400() {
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

