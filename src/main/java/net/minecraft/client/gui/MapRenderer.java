package net.minecraft.client.gui;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

@Environment(EnvType.CLIENT)
public class MapRenderer implements AutoCloseable {
    private static final ResourceLocation MAP_ICONS_LOCATION = new ResourceLocation("textures/map/map_icons.png");
    static final RenderType MAP_ICONS = RenderType.text(MAP_ICONS_LOCATION);
    private static final int WIDTH = 128;
    private static final int HEIGHT = 128;
    final TextureManager textureManager;
    private final Int2ObjectMap<MapRenderer.MapInstance> maps = new Int2ObjectOpenHashMap<>();

    public MapRenderer(TextureManager textureManager) {
        this.textureManager = textureManager;
    }

    public void update(int i, MapItemSavedData mapItemSavedData) {
        this.getOrCreateMapInstance(i, mapItemSavedData).forceUpload();
    }

    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int i, MapItemSavedData mapItemSavedData, boolean active, int packedLight) {
        this.getOrCreateMapInstance(i, mapItemSavedData).draw(poseStack, bufferSource, active, packedLight);
    }

    private MapRenderer.MapInstance getOrCreateMapInstance(int i, MapItemSavedData mapItemSavedData) {
        return this.maps.compute(i, (integer, mapInstance) -> {
            if (mapInstance == null) {
                return new MapRenderer.MapInstance(integer, mapItemSavedData);
            }

            mapInstance.replaceMapData(mapItemSavedData);
            return (MapRenderer.MapInstance)mapInstance;
        });
    }

    /**
     * Clears the currently loaded maps and removes their corresponding textures
     */
    public void resetData() {
        for (MapRenderer.MapInstance mapInstance : this.maps.values()) {
            mapInstance.close();
        }

        this.maps.clear();
    }

    @Override
    public void close() {
        this.resetData();
    }

    @Environment(EnvType.CLIENT)
    class MapInstance implements AutoCloseable {
        private MapItemSavedData data;
        private final DynamicTexture texture;
        private final RenderType renderType;
        private boolean requiresUpload = true;

        MapInstance(int id, MapItemSavedData data) {
            this.data = data;
            this.texture = new DynamicTexture(128, 128, true);
            ResourceLocation resourceLocation = MapRenderer.this.textureManager.register("map/" + id, this.texture);
            this.renderType = RenderType.text(resourceLocation);
        }

        void replaceMapData(MapItemSavedData data) {
            boolean bl = this.data != data;
            this.data = data;
            this.requiresUpload |= bl;
        }

        public void forceUpload() {
            this.requiresUpload = true;
        }

        /**
         * Updates a map {@link net.minecraft.client.gui.MapItemRenderer.Instance#mapTexture texture}
         */
        private void updateTexture() {
            for (int i = 0; i < 128; i++) {
                for (int j = 0; j < 128; j++) {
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

        void draw(PoseStack poseStack, MultiBufferSource bufferSource, boolean active, int packedLight) {
            if (this.requiresUpload) {
                this.updateTexture();
                this.requiresUpload = false;
            }

            int i = 0;
            int j = 0;
            float f = 0.0F;
            Matrix4f matrix4f = poseStack.last().pose();
            VertexConsumer vertexConsumer = bufferSource.getBuffer(this.renderType);
            vertexConsumer.vertex(matrix4f, 0.0F, 128.0F, -0.01F).color(255, 255, 255, 255).uv(0.0F, 1.0F).uv2(packedLight).endVertex();
            vertexConsumer.vertex(matrix4f, 128.0F, 128.0F, -0.01F).color(255, 255, 255, 255).uv(1.0F, 1.0F).uv2(packedLight).endVertex();
            vertexConsumer.vertex(matrix4f, 128.0F, 0.0F, -0.01F).color(255, 255, 255, 255).uv(1.0F, 0.0F).uv2(packedLight).endVertex();
            vertexConsumer.vertex(matrix4f, 0.0F, 0.0F, -0.01F).color(255, 255, 255, 255).uv(0.0F, 0.0F).uv2(packedLight).endVertex();
            int k = 0;

            for (MapDecoration mapDecoration : this.data.getDecorations()) {
                if (!active || mapDecoration.renderOnFrame()) {
                    poseStack.pushPose();
                    poseStack.translate(0.0F + mapDecoration.getX() / 2.0F + 64.0F, 0.0F + mapDecoration.getY() / 2.0F + 64.0F, -0.02F);
                    poseStack.mulPose(Vector3f.ZP.rotationDegrees(mapDecoration.getRot() * 360 / 16.0F));
                    poseStack.scale(4.0F, 4.0F, 3.0F);
                    poseStack.translate(-0.125, 0.125, 0.0);
                    byte b = mapDecoration.getImage();
                    float g = (b % 16 + 0) / 16.0F;
                    float h = (b / 16 + 0) / 16.0F;
                    float l = (b % 16 + 1) / 16.0F;
                    float m = (b / 16 + 1) / 16.0F;
                    Matrix4f matrix4f2 = poseStack.last().pose();
                    float n = -0.001F;
                    VertexConsumer vertexConsumer2 = bufferSource.getBuffer(MapRenderer.MAP_ICONS);
                    vertexConsumer2.vertex(matrix4f2, -1.0F, 1.0F, k * -0.001F).color(255, 255, 255, 255).uv(g, h).uv2(packedLight).endVertex();
                    vertexConsumer2.vertex(matrix4f2, 1.0F, 1.0F, k * -0.001F).color(255, 255, 255, 255).uv(l, h).uv2(packedLight).endVertex();
                    vertexConsumer2.vertex(matrix4f2, 1.0F, -1.0F, k * -0.001F).color(255, 255, 255, 255).uv(l, m).uv2(packedLight).endVertex();
                    vertexConsumer2.vertex(matrix4f2, -1.0F, -1.0F, k * -0.001F).color(255, 255, 255, 255).uv(g, m).uv2(packedLight).endVertex();
                    poseStack.popPose();
                    if (mapDecoration.getName() != null) {
                        Font font = Minecraft.getInstance().font;
                        Component component = mapDecoration.getName();
                        float o = font.width(component);
                        float p = Mth.clamp(25.0F / o, 0.0F, 6.0F / 9.0F);
                        poseStack.pushPose();
                        poseStack.translate(
                            0.0F + mapDecoration.getX() / 2.0F + 64.0F - o * p / 2.0F, 0.0F + mapDecoration.getY() / 2.0F + 64.0F + 4.0F, -0.025F
                        );
                        poseStack.scale(p, p, 1.0F);
                        poseStack.translate(0.0, 0.0, -0.1F);
                        font.drawInBatch(component, 0.0F, 0.0F, -1, false, poseStack.last().pose(), bufferSource, false, Integer.MIN_VALUE, packedLight);
                        poseStack.popPose();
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

