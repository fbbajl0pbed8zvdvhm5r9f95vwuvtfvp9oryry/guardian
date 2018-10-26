package net.minecraft.client.render;

import com.google.common.collect.Maps;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GameGui;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.map.MapDecoration;
import net.minecraft.world.map.SavedMapData;

@Environment(EnvType.CLIENT)
public class MapRenderer implements AutoCloseable {
    private static final Identifier MAP_ICONS_LOCATION = new Identifier("textures/map/map_icons.png");
    private final TextureManager textureManager;
    private final Map<String, MapRenderer.Texture> mapTextures = Maps.newHashMap();

    public MapRenderer(TextureManager textureManager) {
        this.textureManager = textureManager;
    }

    public void updateTexture(SavedMapData savedMapData) {
        this.getMapTexture(savedMapData).updateTexture();
    }

    public void draw(SavedMapData savedMapData, boolean bl) {
        this.getMapTexture(savedMapData).draw(bl);
    }

    private MapRenderer.Texture getMapTexture(SavedMapData savedMapData) {
        MapRenderer.Texture texture = this.mapTextures.get(savedMapData.getId());
        if (texture == null) {
            texture = new MapRenderer.Texture(savedMapData);
            this.mapTextures.put(savedMapData.getId(), texture);
        }

        return texture;
    }

    @Nullable
    public MapRenderer.Texture getTexture(String string) {
        return this.mapTextures.get(string);
    }

    public void clearStateTextures() {
        for (MapRenderer.Texture texture : this.mapTextures.values()) {
            texture.close();
        }

        this.mapTextures.clear();
    }

    @Nullable
    public SavedMapData getTextureMapData(@Nullable MapRenderer.Texture texture) {
        return texture != null ? texture.mapData : null;
    }

    @Override
    public void close() {
        this.clearStateTextures();
    }

    @Environment(EnvType.CLIENT)
    class Texture implements AutoCloseable {
        private final SavedMapData mapData;
        private final DynamicTexture texture;
        private final Identifier currentTexture;

        private Texture(SavedMapData savedMapData) {
            this.mapData = savedMapData;
            this.texture = new DynamicTexture(128, 128, true);
            this.currentTexture = MapRenderer.this.textureManager.register("map/" + savedMapData.getId(), this.texture);
        }

        private void updateTexture() {
            for (int i = 0; i < 128; i++) {
                for (int j = 0; j < 128; j++) {
                    int k = j + i * 128;
                    int l = this.mapData.colors[k] & 255;
                    if (l / 4 == 0) {
                        this.texture.getPixels().setPixelRGBA(j, i, (k + k / 128 & 1) * 8 + 16 << 24);
                    } else {
                        this.texture.getPixels().setPixelRGBA(j, i, MapColor.BY_ID[l / 4].getColor(l & 3));
                    }
                }
            }

            this.texture.upload();
        }

        private void draw(boolean bl) {
            int i = 0;
            int j = 0;
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.getBuffer();
            float f = 0.0F;
            MapRenderer.this.textureManager.bind(this.currentTexture);
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE
            );
            GlStateManager.disableAlphaTest();
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
            bufferBuilder.vertex(0.0, 128.0, -0.01F).texture(0.0, 1.0).nextVertex();
            bufferBuilder.vertex(128.0, 128.0, -0.01F).texture(1.0, 1.0).nextVertex();
            bufferBuilder.vertex(128.0, 0.0, -0.01F).texture(1.0, 0.0).nextVertex();
            bufferBuilder.vertex(0.0, 0.0, -0.01F).texture(0.0, 0.0).nextVertex();
            tesselator.end();
            GlStateManager.enableAlphaTest();
            GlStateManager.disableBlend();
            int k = 0;

            for (MapDecoration mapDecoration : this.mapData.decorations.values()) {
                if (!bl || mapDecoration.isVisibleInItemFrame()) {
                    MapRenderer.this.textureManager.bind(MapRenderer.MAP_ICONS_LOCATION);
                    GlStateManager.m_55305366();
                    GlStateManager.m_36201038(0.0F + mapDecoration.getX() / 2.0F + 64.0F, 0.0F + mapDecoration.getY() / 2.0F + 64.0F, -0.02F);
                    GlStateManager.m_51248307(mapDecoration.getRotation() * 360 / 16.0F, 0.0F, 0.0F, 1.0F);
                    GlStateManager.m_77345436(4.0F, 4.0F, 3.0F);
                    GlStateManager.m_36201038(-0.125F, 0.125F, 0.0F);
                    byte b = mapDecoration.getType();
                    float g = (b % 16 + 0) / 16.0F;
                    float h = (b / 16 + 0) / 16.0F;
                    float l = (b % 16 + 1) / 16.0F;
                    float m = (b / 16 + 1) / 16.0F;
                    bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
                    GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
                    float n = -0.001F;
                    bufferBuilder.vertex(-1.0, 1.0, k * -0.001F).texture(g, h).nextVertex();
                    bufferBuilder.vertex(1.0, 1.0, k * -0.001F).texture(l, h).nextVertex();
                    bufferBuilder.vertex(1.0, -1.0, k * -0.001F).texture(l, m).nextVertex();
                    bufferBuilder.vertex(-1.0, -1.0, k * -0.001F).texture(g, m).nextVertex();
                    tesselator.end();
                    GlStateManager.m_23590488();
                    if (mapDecoration.getName() != null) {
                        TextRenderer textRenderer = Minecraft.getInstance().textRenderer;
                        String string = mapDecoration.getName().getFormattedString();
                        float o = textRenderer.getWidth(string);
                        float p = MathHelper.clamp(25.0F / o, 0.0F, 6.0F / textRenderer.fontHeight);
                        GlStateManager.m_55305366();
                        GlStateManager.m_36201038(
                            0.0F + mapDecoration.getX() / 2.0F + 64.0F - o * p / 2.0F, 0.0F + mapDecoration.getY() / 2.0F + 64.0F + 4.0F, -0.025F
                        );
                        GlStateManager.m_77345436(p, p, 1.0F);
                        GameGui.fill(-1, -1, (int)o, textRenderer.fontHeight - 1, Integer.MIN_VALUE);
                        GlStateManager.m_36201038(0.0F, 0.0F, -0.1F);
                        textRenderer.draw(string, 0.0F, 0.0F, -1);
                        GlStateManager.m_23590488();
                    }

                    k++;
                }
            }

            GlStateManager.m_55305366();
            GlStateManager.m_36201038(0.0F, 0.0F, -0.04F);
            GlStateManager.m_77345436(1.0F, 1.0F, 1.0F);
            GlStateManager.m_23590488();
        }

        @Override
        public void close() {
            this.texture.close();
        }
    }
}

