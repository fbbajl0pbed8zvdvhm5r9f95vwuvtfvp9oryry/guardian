package net.minecraft;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.GlyphMetrics;
import net.minecraft.client.font.GlyphProvider;
import net.minecraft.client.font.TextDrawable;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.info.BakedGlyph;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.texture.FixedGlyphProvider;
import net.minecraft.client.texture.PlayerSkinCache;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class class_11879 {
    private static final float field_62468 = 8.0F;
    private static final float field_62469 = 8.0F;
    static final GlyphMetrics field_62470 = GlyphMetrics.empty(8.0F);
    final PlayerSkinCache field_62471;
    private final LoadingCache<StyleSpriteSource.Player, GlyphProvider> field_62472 = CacheBuilder.newBuilder()
        .expireAfterAccess(PlayerSkinCache.field_62478)
        .build(new CacheLoader<StyleSpriteSource.Player, GlyphProvider>() {
            public GlyphProvider load(StyleSpriteSource.Player player) {
                final Supplier<PlayerSkinCache.Entry> supplier = class_11879.this.field_62471.method_74050(player.profile());
                final boolean bl = player.hat();
                return new FixedGlyphProvider(new BakedGlyph() {
                    @Override
                    public GlyphMetrics glyph() {
                        return class_11879.field_62470;
                    }

                    @Override
                    public TextDrawable create(float x, float y, int color, int shadowColor, Style style, float boldOffset, float shadowOffset) {
                        return new class_11879.class_11880(supplier, bl, x, y, color, shadowColor, shadowOffset);
                    }
                });
            }
        });

    public class_11879(PlayerSkinCache playerSkinCache) {
        this.field_62471 = playerSkinCache;
    }

    public GlyphProvider method_74040(StyleSpriteSource.Player player) {
        return this.field_62472.getUnchecked(player);
    }

    @Environment(EnvType.CLIENT)
    record class_11880(Supplier<PlayerSkinCache.Entry> skin, boolean hat, float x, float y, int color, int shadowColor, float shadowOffset)
        implements class_11878 {
        @Override
        public void draw(Matrix4f matrix4f, VertexConsumer vertexConsumer, int i, float f, float g, float h, int j) {
            float k = f + this.getEffectiveMinX();
            float l = f + this.getEffectiveMaxX();
            float m = g + this.getEffectiveMinY();
            float n = g + this.getEffectiveMaxY();
            method_74042(matrix4f, vertexConsumer, i, k, l, m, n, h, j, 8.0F, 8.0F, 8, 8, 64, 64);
            if (this.hat) {
                method_74042(matrix4f, vertexConsumer, i, k, l, m, n, h, j, 40.0F, 8.0F, 8, 8, 64, 64);
            }
        }

        private static void method_74042(
            Matrix4f matrix4f,
            VertexConsumer vertexConsumer,
            int i,
            float f,
            float g,
            float h,
            float j,
            float k,
            int l,
            float m,
            float n,
            int o,
            int p,
            int q,
            int r
        ) {
            float s = (m + 0.0F) / q;
            float t = (m + o) / q;
            float u = (n + 0.0F) / r;
            float v = (n + p) / r;
            vertexConsumer.vertex(matrix4f, f, h, k).texture(s, u).color(l).light(i);
            vertexConsumer.vertex(matrix4f, f, j, k).texture(s, v).color(l).light(i);
            vertexConsumer.vertex(matrix4f, g, j, k).texture(t, v).color(l).light(i);
            vertexConsumer.vertex(matrix4f, g, h, k).texture(t, u).color(l).light(i);
        }

        @Override
        public RenderLayer getRenderLayer(TextRenderer.TextLayerType type) {
            return this.skin.get().method_74052().getRenderLayer(type);
        }

        @Override
        public RenderPipeline getPipeline() {
            return this.skin.get().method_74052().guiPipeline();
        }

        @Override
        public GpuTextureView textureView() {
            return this.skin.get().method_74051();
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

