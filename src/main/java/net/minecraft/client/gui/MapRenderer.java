package net.minecraft.client.gui;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.block.MaterialColor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.util.math.Matrix4f;
import net.minecraft.client.util.math.Vector3f;
import net.minecraft.item.map.MapIcon;
import net.minecraft.item.map.MapState;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class MapRenderer implements AutoCloseable {
    private static final Identifier MAP_ICONS_TEXTURE = new Identifier("textures/map/map_icons.png");
    private final TextureManager textureManager;
    private final Map<String, MapRenderer.MapTexture> mapTextures = Maps.newHashMap();

    public MapRenderer(TextureManager textureManager) {
        this.textureManager = textureManager;
    }

    public void updateTexture(MapState mapState) {
        this.getMapTexture(mapState).updateTexture();
    }

    public void draw(class_4587 lvt1, class_4597 lvt2, MapState mapState, boolean bl) {
        this.getMapTexture(mapState).draw(lvt1, lvt2, bl);
    }

    private MapRenderer.MapTexture getMapTexture(MapState mapState) {
        MapRenderer.MapTexture mapTexture = this.mapTextures.get(mapState.getId());
        if (mapTexture == null) {
            mapTexture = new MapRenderer.MapTexture(mapState);
            this.mapTextures.put(mapState.getId(), mapTexture);
        }

        return mapTexture;
    }

    @Nullable
    public MapRenderer.MapTexture getTexture(String string) {
        return this.mapTextures.get(string);
    }

    public void clearStateTextures() {
        for (MapRenderer.MapTexture mapTexture : this.mapTextures.values()) {
            mapTexture.close();
        }

        this.mapTextures.clear();
    }

    @Nullable
    public MapState getState(@Nullable MapRenderer.MapTexture mapTexture) {
        return mapTexture != null ? mapTexture.mapState : null;
    }

    @Override
    public void close() {
        this.clearStateTextures();
    }

    @Environment(EnvType.CLIENT)
    class MapTexture implements AutoCloseable {
        private final MapState mapState;
        private final NativeImageBackedTexture texture;
        private final Identifier id;

        private MapTexture(MapState mapState) {
            this.mapState = mapState;
            this.texture = new NativeImageBackedTexture(128, 128, true);
            this.id = MapRenderer.this.textureManager.registerDynamicTexture("map/" + mapState.getId(), this.texture);
        }

        private void updateTexture() {
            for (int i = 0; i < 128; i++) {
                for (int j = 0; j < 128; j++) {
                    int k = j + i * 128;
                    int l = this.mapState.colors[k] & 255;
                    if (l / 4 == 0) {
                        this.texture.getImage().setPixelRGBA(j, i, (k + k / 128 & 1) * 8 + 16 << 24);
                    } else {
                        this.texture.getImage().setPixelRGBA(j, i, MaterialColor.COLORS[l / 4].getRenderColor(l & 3));
                    }
                }
            }

            this.texture.upload();
        }

        private void draw(class_4587 lvt1, class_4597 lvt2, boolean bl) {
            int i = 0;
            int j = 0;
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder bufferBuilder = tessellator.getBufferBuilder();
            float f = 0.0F;
            Matrix4f matrix4f = lvt1.method_22910();
            MapRenderer.this.textureManager.bindTexture(this.id);
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(
                GlStateManager.class_4535.ONE, GlStateManager.class_4534.ONE_MINUS_SRC_ALPHA, GlStateManager.class_4535.ZERO, GlStateManager.class_4534.ONE
            );
            RenderSystem.disableAlphaTest();
            bufferBuilder.begin(7, VertexFormats.POSITION_UV);
            bufferBuilder.method_22918(matrix4f, 0.0F, 128.0F, -0.01F).texture(0.0F, 1.0F).next();
            bufferBuilder.method_22918(matrix4f, 128.0F, 128.0F, -0.01F).texture(1.0F, 1.0F).next();
            bufferBuilder.method_22918(matrix4f, 128.0F, 0.0F, -0.01F).texture(1.0F, 0.0F).next();
            bufferBuilder.method_22918(matrix4f, 0.0F, 0.0F, -0.01F).texture(0.0F, 0.0F).next();
            tessellator.draw();
            RenderSystem.enableAlphaTest();
            RenderSystem.disableBlend();
            int k = 0;

            for (MapIcon mapIcon : this.mapState.icons.values()) {
                if (!bl || mapIcon.isAlwaysRendered()) {
                    MapRenderer.this.textureManager.bindTexture(MapRenderer.MAP_ICONS_TEXTURE);
                    lvt1.method_22903();
                    lvt1.method_22904(0.0F + mapIcon.getX() / 2.0F + 64.0F, 0.0F + mapIcon.getZ() / 2.0F + 64.0F, -0.02F);
                    lvt1.method_22907(Vector3f.field_20707.method_23214(mapIcon.getRotation() * 360 / 16.0F, true));
                    lvt1.method_22905(4.0F, 4.0F, 3.0F);
                    lvt1.method_22904(-0.125, 0.125, 0.0);
                    byte b = mapIcon.getTypeId();
                    float g = (b % 16 + 0) / 16.0F;
                    float h = (b / 16 + 0) / 16.0F;
                    float l = (b % 16 + 1) / 16.0F;
                    float m = (b / 16 + 1) / 16.0F;
                    Matrix4f matrix4f2 = lvt1.method_22910();
                    bufferBuilder.begin(7, VertexFormats.POSITION_UV_COLOR);
                    float n = -0.001F;
                    bufferBuilder.method_22918(matrix4f2, -1.0F, 1.0F, k * -0.001F).texture(g, h).color(255, 255, 255, 255).next();
                    bufferBuilder.method_22918(matrix4f2, 1.0F, 1.0F, k * -0.001F).texture(l, h).color(255, 255, 255, 255).next();
                    bufferBuilder.method_22918(matrix4f2, 1.0F, -1.0F, k * -0.001F).texture(l, m).color(255, 255, 255, 255).next();
                    bufferBuilder.method_22918(matrix4f2, -1.0F, -1.0F, k * -0.001F).texture(g, m).color(255, 255, 255, 255).next();
                    bufferBuilder.end();
                    BufferRenderer.draw(bufferBuilder);
                    lvt1.method_22909();
                    if (mapIcon.getText() != null) {
                        TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
                        String string = mapIcon.getText().asFormattedString();
                        float o = textRenderer.getStringWidth(string);
                        float p = MathHelper.clamp(25.0F / o, 0.0F, 6.0F / 9.0F);
                        lvt1.method_22903();
                        lvt1.method_22904(0.0F + mapIcon.getX() / 2.0F + 64.0F - o * p / 2.0F, 0.0F + mapIcon.getZ() / 2.0F + 64.0F + 4.0F, -0.025F);
                        lvt1.method_22905(p, p, 1.0F);
                        DrawableHelper.fill(lvt1.method_22910(), -1, -1, (int)o, 9 - 1, Integer.MIN_VALUE);
                        lvt1.method_22904(0.0, 0.0, -0.1F);
                        RenderSystem.enableAlphaTest();
                        textRenderer.method_22942(string, 0.0F, 0.0F, -1, false, lvt1.method_22910(), lvt2, false, 0, 15728880);
                        lvt1.method_22909();
                    }

                    k++;
                }
            }
        }

        @Override
        public void close() {
            this.texture.close();
        }
    }
}

