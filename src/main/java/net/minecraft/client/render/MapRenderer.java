package net.minecraft.client.render;

import com.google.common.collect.Maps;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.resource.Identifier;
import net.minecraft.world.map.MapDecoration;
import net.minecraft.world.map.SavedMapData;

@Environment(EnvType.CLIENT)
public class MapRenderer {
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
        MapRenderer.Texture texture = this.mapTextures.get(savedMapData.id);
        if (texture == null) {
            texture = new MapRenderer.Texture(savedMapData);
            this.mapTextures.put(savedMapData.id, texture);
        }

        return texture;
    }

    @Nullable
    public MapRenderer.Texture getTexture(String string) {
        return this.mapTextures.get(string);
    }

    public void clearStateTextures() {
        for (MapRenderer.Texture texture : this.mapTextures.values()) {
            this.textureManager.close(texture.currentTexture);
        }

        this.mapTextures.clear();
    }

    @Nullable
    public SavedMapData getTextureMapData(@Nullable MapRenderer.Texture texture) {
        return texture != null ? texture.mapData : null;
    }

    @Environment(EnvType.CLIENT)
    class Texture {
        private final SavedMapData mapData;
        private final DynamicTexture texture;
        private final Identifier currentTexture;
        private final int[] colors;

        private Texture(SavedMapData savedMapData) {
            this.mapData = savedMapData;
            this.texture = new DynamicTexture(128, 128);
            this.colors = this.texture.getPixels();
            this.currentTexture = MapRenderer.this.textureManager.register("map/" + savedMapData.id, this.texture);

            for (int i = 0; i < this.colors.length; i++) {
                this.colors[i] = 0;
            }
        }

        private void updateTexture() {
            for (int i = 0; i < 16384; i++) {
                int j = this.mapData.colors[i] & 255;
                if (j / 4 == 0) {
                    this.colors[i] = (i + i / 128 & 1) * 8 + 16 << 24;
                } else {
                    this.colors[i] = MapColor.BY_ID[j / 4].getColor(j & 3);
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
            MapRenderer.this.textureManager.bind(MapRenderer.MAP_ICONS_LOCATION);
            int k = 0;

            for (MapDecoration mapDecoration : this.mapData.decorations.values()) {
                if (!bl || mapDecoration.isVisibleInItemFrame()) {
                    GlStateManager.pushMatrix();
                    GlStateManager.translatef(0.0F + mapDecoration.getX() / 2.0F + 64.0F, 0.0F + mapDecoration.getY() / 2.0F + 64.0F, -0.02F);
                    GlStateManager.rotatef(mapDecoration.getRotation() * 360 / 16.0F, 0.0F, 0.0F, 1.0F);
                    GlStateManager.scalef(4.0F, 4.0F, 3.0F);
                    GlStateManager.translatef(-0.125F, 0.125F, 0.0F);
                    byte b = mapDecoration.getType();
                    float g = (b % 4 + 0) / 4.0F;
                    float h = (b / 4 + 0) / 4.0F;
                    float l = (b % 4 + 1) / 4.0F;
                    float m = (b / 4 + 1) / 4.0F;
                    bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
                    float n = -0.001F;
                    bufferBuilder.vertex(-1.0, 1.0, k * -0.001F).texture(g, h).nextVertex();
                    bufferBuilder.vertex(1.0, 1.0, k * -0.001F).texture(l, h).nextVertex();
                    bufferBuilder.vertex(1.0, -1.0, k * -0.001F).texture(l, m).nextVertex();
                    bufferBuilder.vertex(-1.0, -1.0, k * -0.001F).texture(g, m).nextVertex();
                    tesselator.end();
                    GlStateManager.popMatrix();
                    k++;
                }
            }

            GlStateManager.pushMatrix();
            GlStateManager.translatef(0.0F, 0.0F, -0.04F);
            GlStateManager.scalef(1.0F, 1.0F, 1.0F);
            GlStateManager.popMatrix();
        }
    }
}

