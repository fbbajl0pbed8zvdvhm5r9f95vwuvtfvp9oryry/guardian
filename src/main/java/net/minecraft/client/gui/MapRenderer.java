package net.minecraft.client.gui;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Iterator;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

@Environment(EnvType.CLIENT)
public class MapRenderer implements AutoCloseable {
    private static final ResourceLocation MAP_ICONS_LOCATION = new ResourceLocation("textures/map/map_icons.png");
    static final RenderType MAP_ICONS;
    private static final int WIDTH = 128;
    private static final int HEIGHT = 128;
    final TextureManager textureManager;
    private final Int2ObjectMap<MapInstance> maps = new Int2ObjectOpenHashMap();

    public MapRenderer(TextureManager textureManager) {
        this.textureManager = textureManager;
    }

    public void update(int i, MapItemSavedData mapItemSavedData) {
        this.getOrCreateMapInstance(i, mapItemSavedData).forceUpload();
    }

    public void render(PoseStack poseStack, MultiBufferSource multiBufferSource, int i, MapItemSavedData mapItemSavedData, boolean bl, int j) {
        this.getOrCreateMapInstance(i, mapItemSavedData).draw(poseStack, multiBufferSource, bl, j);
    }

    private MapInstance getOrCreateMapInstance(int i, MapItemSavedData mapItemSavedData) {
        return (MapInstance)this.maps.compute(i, (integer, mapInstance) -> {
            if (mapInstance == null) {
                return new MapInstance(integer, mapItemSavedData);
            } else {
                mapInstance.replaceMapData(mapItemSavedData);
                return mapInstance;
            }
        });
    }

    public void resetData() {
        ObjectIterator var1 = this.maps.values().iterator();

        while(var1.hasNext()) {
            MapInstance mapInstance = (MapInstance)var1.next();
            mapInstance.close();
        }

        this.maps.clear();
    }

    public void close() {
        this.resetData();
    }

    static {
        MAP_ICONS = RenderType.text(MAP_ICONS_LOCATION);
    }

    @Environment(EnvType.CLIENT)
    private class MapInstance implements AutoCloseable {
        private MapItemSavedData data;
        private final DynamicTexture texture;
        private final RenderType renderType;
        private boolean requiresUpload = true;

        MapInstance(int i, MapItemSavedData mapItemSavedData) {
            this.data = mapItemSavedData;
            this.texture = new DynamicTexture(128, 128, true);
            ResourceLocation resourceLocation = MapRenderer.this.textureManager.register("map/" + i, this.texture);
            this.renderType = RenderType.text(resourceLocation);
        }

        void replaceMapData(MapItemSavedData mapItemSavedData) {
            boolean bl = this.data != mapItemSavedData;
            this.data = mapItemSavedData;
            this.requiresUpload |= bl;
        }

        public void forceUpload() {
            this.requiresUpload = true;
        }

        private void updateTexture() {
            for(int i = 0; i < 128; ++i) {
                for(int j = 0; j < 128; ++j) {
                    int k = j + i * 128;
                    int l = this.data.colors[k] & 255;
                    if (l / 4 == 0) {
                        this.texture.getPixels().setPixelRGBA(j, i, 0);
                    } else {
                        this.texture.getPixels().setPixelRGBA(j, i, MaterialColor.MATERIAL_COLORS[l / 4].calculateRGBColor(l & 3));
                    }
                }
            }

            this.texture.upload();
        }

        void draw(PoseStack poseStack, MultiBufferSource multiBufferSource, boolean bl, int i) {
            if (this.requiresUpload) {
                this.updateTexture();
                this.requiresUpload = false;
            }

            int j = false;
            int k = false;
            float f = 0.0F;
            Matrix4f matrix4f = poseStack.last().pose();
            VertexConsumer vertexConsumer = multiBufferSource.getBuffer(this.renderType);
            vertexConsumer.vertex(matrix4f, 0.0F, 128.0F, -0.01F).color(255, 255, 255, 255).uv(0.0F, 1.0F).uv2(i).endVertex();
            vertexConsumer.vertex(matrix4f, 128.0F, 128.0F, -0.01F).color(255, 255, 255, 255).uv(1.0F, 1.0F).uv2(i).endVertex();
            vertexConsumer.vertex(matrix4f, 128.0F, 0.0F, -0.01F).color(255, 255, 255, 255).uv(1.0F, 0.0F).uv2(i).endVertex();
            vertexConsumer.vertex(matrix4f, 0.0F, 0.0F, -0.01F).color(255, 255, 255, 255).uv(0.0F, 0.0F).uv2(i).endVertex();
            int l = 0;
            Iterator var11 = this.data.getDecorations().iterator();

            while(true) {
                MapDecoration mapDecoration;
                do {
                    if (!var11.hasNext()) {
                        return;
                    }

                    mapDecoration = (MapDecoration)var11.next();
                } while(bl && !mapDecoration.renderOnFrame());

                poseStack.pushPose();
                poseStack.translate((double)(0.0F + (float)mapDecoration.getX() / 2.0F + 64.0F), (double)(0.0F + (float)mapDecoration.getY() / 2.0F + 64.0F), -0.019999999552965164);
                poseStack.mulPose(Vector3f.ZP.rotationDegrees((float)(mapDecoration.getRot() * 360) / 16.0F));
                poseStack.scale(4.0F, 4.0F, 3.0F);
                poseStack.translate(-0.125, 0.125, 0.0);
                byte b = mapDecoration.getImage();
                float g = (float)(b % 16 + 0) / 16.0F;
                float h = (float)(b / 16 + 0) / 16.0F;
                float m = (float)(b % 16 + 1) / 16.0F;
                float n = (float)(b / 16 + 1) / 16.0F;
                Matrix4f matrix4f2 = poseStack.last().pose();
                float o = -0.001F;
                VertexConsumer vertexConsumer2 = multiBufferSource.getBuffer(MapRenderer.MAP_ICONS);
                vertexConsumer2.vertex(matrix4f2, -1.0F, 1.0F, (float)l * -0.001F).color(255, 255, 255, 255).uv(g, h).uv2(i).endVertex();
                vertexConsumer2.vertex(matrix4f2, 1.0F, 1.0F, (float)l * -0.001F).color(255, 255, 255, 255).uv(m, h).uv2(i).endVertex();
                vertexConsumer2.vertex(matrix4f2, 1.0F, -1.0F, (float)l * -0.001F).color(255, 255, 255, 255).uv(m, n).uv2(i).endVertex();
                vertexConsumer2.vertex(matrix4f2, -1.0F, -1.0F, (float)l * -0.001F).color(255, 255, 255, 255).uv(g, n).uv2(i).endVertex();
                poseStack.popPose();
                if (mapDecoration.getName() != null) {
                    Font font = Minecraft.getInstance().font;
                    Component component = mapDecoration.getName();
                    float p = (float)font.width((FormattedText)component);
                    float var10000 = 25.0F / p;
                    Objects.requireNonNull(font);
                    float q = Mth.clamp(var10000, 0.0F, 6.0F / 9.0F);
                    poseStack.pushPose();
                    poseStack.translate((double)(0.0F + (float)mapDecoration.getX() / 2.0F + 64.0F - p * q / 2.0F), (double)(0.0F + (float)mapDecoration.getY() / 2.0F + 64.0F + 4.0F), -0.02500000037252903);
                    poseStack.scale(q, q, 1.0F);
                    poseStack.translate(0.0, 0.0, -0.10000000149011612);
                    font.drawInBatch((Component)component, 0.0F, 0.0F, -1, false, poseStack.last().pose(), multiBufferSource, false, Integer.MIN_VALUE, i);
                    poseStack.popPose();
                }

                ++l;
            }
        }

        public void close() {
            this.texture.close();
        }
    }
}

