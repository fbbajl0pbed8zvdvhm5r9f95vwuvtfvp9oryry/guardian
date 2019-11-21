package net.minecraft.client.gui;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import java.util.Iterator;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

@Environment(EnvType.CLIENT)
public class MapRenderer implements AutoCloseable {
    public static final ResourceLocation MAP_BACKGROUND_LOCATION = new ResourceLocation("textures/map/map_background.png");
    public static final RenderType MAP_BACKGROUND;
    private static final ResourceLocation MAP_ICONS_LOCATION;
    private static final RenderType MAP_ICONS;
    private final TextureManager textureManager;
    private final Map<String, MapInstance> maps = Maps.newHashMap();

    public MapRenderer(TextureManager textureManager) {
        this.textureManager = textureManager;
    }

    public void update(MapItemSavedData mapItemSavedData) {
        this.getMapInstance(mapItemSavedData).updateTexture();
    }

    public void render(PoseStack poseStack, MultiBufferSource multiBufferSource, MapItemSavedData mapItemSavedData, boolean bl, int i) {
        this.getMapInstance(mapItemSavedData).draw(poseStack, multiBufferSource, bl, i);
    }

    private MapInstance getMapInstance(MapItemSavedData mapItemSavedData) {
        MapInstance mapInstance = (MapInstance)this.maps.get(mapItemSavedData.getId());
        if (mapInstance == null) {
            mapInstance = new MapInstance(mapItemSavedData);
            this.maps.put(mapItemSavedData.getId(), mapInstance);
        }

        return mapInstance;
    }

    @Nullable
    public MapInstance getMapInstanceIfExists(String string) {
        return (MapInstance)this.maps.get(string);
    }

    public void resetData() {
        Iterator var1 = this.maps.values().iterator();

        while(var1.hasNext()) {
            MapInstance mapInstance = (MapInstance)var1.next();
            mapInstance.close();
        }

        this.maps.clear();
    }

    @Nullable
    public MapItemSavedData getData(@Nullable MapInstance mapInstance) {
        return mapInstance != null ? mapInstance.data : null;
    }

    public void close() {
        this.resetData();
    }

    static {
        MAP_BACKGROUND = RenderType.text(MAP_BACKGROUND_LOCATION);
        MAP_ICONS_LOCATION = new ResourceLocation("textures/map/map_icons.png");
        MAP_ICONS = RenderType.text(MAP_ICONS_LOCATION);
    }

    @Environment(EnvType.CLIENT)
    class MapInstance implements AutoCloseable {
        private final MapItemSavedData data;
        private final DynamicTexture texture;
        private final RenderType renderType;

        private MapInstance(MapItemSavedData mapItemSavedData) {
            this.data = mapItemSavedData;
            this.texture = new DynamicTexture(128, 128, true);
            ResourceLocation resourceLocation = MapRenderer.this.textureManager.register("map/" + mapItemSavedData.getId(), this.texture);
            this.renderType = RenderType.text(resourceLocation);
        }

        private void updateTexture() {
            for(int i = 0; i < 128; ++i) {
                for(int j = 0; j < 128; ++j) {
                    int k = j + i * 128;
                    int l = this.data.colors[k] & 255;
                    if (l / 4 == 0) {
                        this.texture.getPixels().setPixelRGBA(j, i, (k + k / 128 & 1) * 8 + 16 << 24);
                    } else {
                        this.texture.getPixels().setPixelRGBA(j, i, MaterialColor.MATERIAL_COLORS[l / 4].calculateRGBColor(l & 3));
                    }
                }
            }

            this.texture.upload();
        }

        private void draw(PoseStack poseStack, MultiBufferSource multiBufferSource, boolean bl, int i) {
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
            Iterator var11 = this.data.decorations.values().iterator();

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
                    String string = mapDecoration.getName().getColoredString();
                    float p = (float)font.width(string);
                    float var10000 = 25.0F / p;
                    font.getClass();
                    float q = Mth.clamp(var10000, 0.0F, 6.0F / 9.0F);
                    poseStack.pushPose();
                    poseStack.translate((double)(0.0F + (float)mapDecoration.getX() / 2.0F + 64.0F - p * q / 2.0F), (double)(0.0F + (float)mapDecoration.getY() / 2.0F + 64.0F + 4.0F), -0.02500000037252903);
                    poseStack.scale(q, q, 1.0F);
                    poseStack.translate(0.0, 0.0, -0.10000000149011612);
                    font.drawInBatch(string, 0.0F, 0.0F, -1, false, poseStack.last().pose(), multiBufferSource, false, Integer.MIN_VALUE, i);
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

