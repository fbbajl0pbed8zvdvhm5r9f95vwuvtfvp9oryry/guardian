package net.minecraft.client.gui.font;

import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class AtlasGlyphProvider {
    private static final float WIDTH = 8.0F;
    private static final float HEIGHT = 8.0F;
    static final GlyphInfo GLYPH_INFO = GlyphInfo.simple(8.0F);
    final TextureAtlas atlas;
    final GlyphRenderTypes renderTypes;
    private final GlyphSource missingWrapper;
    private final Map<ResourceLocation, GlyphSource> wrapperCache = new HashMap<>();
    private final Function<ResourceLocation, GlyphSource> spriteResolver;

    public AtlasGlyphProvider(TextureAtlas atlas) {
        this.atlas = atlas;
        this.renderTypes = GlyphRenderTypes.createForColorTexture(atlas.location());
        TextureAtlasSprite textureAtlasSprite = atlas.missingSprite();
        this.missingWrapper = this.createSprite(textureAtlasSprite);
        this.spriteResolver = resourceLocation -> {
            TextureAtlasSprite textureAtlasSprite2 = atlas.getSprite(resourceLocation);
            return textureAtlasSprite2 == textureAtlasSprite ? this.missingWrapper : this.createSprite(textureAtlasSprite2);
        };
    }

    public GlyphSource sourceForSprite(ResourceLocation path) {
        return this.wrapperCache.computeIfAbsent(path, this.spriteResolver);
    }

    private GlyphSource createSprite(final TextureAtlasSprite sprite) {
        return new SingleSpriteSource(
            new BakedGlyph() {
                @Override
                public GlyphInfo info() {
                    return AtlasGlyphProvider.GLYPH_INFO;
                }

                @Override
                public TextRenderable createGlyph(float x, float y, int color, int shadowColor, Style style, float boldOffset, float shadowOffset) {
                    return new AtlasGlyphProvider.Instance(
                        AtlasGlyphProvider.this.renderTypes, AtlasGlyphProvider.this.atlas.getTextureView(), sprite, x, y, color, shadowColor, shadowOffset
                    );
                }
            }
        );
    }

    @Environment(EnvType.CLIENT)
    record Instance(
        GlyphRenderTypes renderTypes, GpuTextureView textureView, TextureAtlasSprite sprite, float x, float y, int color, int shadowColor, float shadowOffset
    ) implements PlainTextRenderable {
        @Override
        public void renderSprite(Matrix4f pose, VertexConsumer consumer, int packedLight, float x, float y, float z, int color) {
            float f = x + this.left();
            float g = x + this.right();
            float h = y + this.top();
            float i = y + this.bottom();
            consumer.addVertex(pose, f, h, z).setUv(this.sprite.getU0(), this.sprite.getV0()).setColor(color).setLight(packedLight);
            consumer.addVertex(pose, f, i, z).setUv(this.sprite.getU0(), this.sprite.getV1()).setColor(color).setLight(packedLight);
            consumer.addVertex(pose, g, i, z).setUv(this.sprite.getU1(), this.sprite.getV1()).setColor(color).setLight(packedLight);
            consumer.addVertex(pose, g, h, z).setUv(this.sprite.getU1(), this.sprite.getV0()).setColor(color).setLight(packedLight);
        }

        @Override
        public RenderType renderType(Font.DisplayMode displayMode) {
            return this.renderTypes.select(displayMode);
        }

        @Override
        public RenderPipeline guiPipeline() {
            return this.renderTypes.guiPipeline();
        }

        @Override
        public float left() {
            return 0.0F;
        }

        @Override
        public float right() {
            return 8.0F;
        }

        @Override
        public float top() {
            return -1.0F;
        }

        @Override
        public float bottom() {
            return 7.0F;
        }
    }
}

