package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.resource.Identifier;
import net.minecraft.world.map.MapDecoration;
import net.minecraft.world.map.SavedMapData;

@Environment(EnvType.CLIENT)
class MapRenderer__Texture {
    private final SavedMapData mapData;
    private final DynamicTexture texture;
    private final Identifier currentTexture;
    private final int[] colors;

    private MapRenderer__Texture(MapRenderer var1, SavedMapData var2) {
        this.renderer = var1;
        this.mapData = var2;
        this.texture = new DynamicTexture(128, 128);
        this.colors = this.texture.getPixels();
        this.currentTexture = MapRenderer.getTextureManager(var1).register("map/" + var2.id, this.texture);

        for (int var3 = 0; var3 < this.colors.length; var3++) {
            this.colors[var3] = 0;
        }
    }

    private void updateTexture() {
        for (int var1 = 0; var1 < 16384; var1++) {
            int var2 = this.mapData.colors[var1] & 255;
            if (var2 / 4 == 0) {
                this.colors[var1] = (var1 + var1 / 128 & 1) * 8 + 16 << 24;
            } else {
                this.colors[var1] = MapColor.BY_ID[var2 / 4].getColor(var2 & 3);
            }
        }

        this.texture.upload();
    }

    private void draw(boolean var1) {
        byte var2 = 0;
        byte var3 = 0;
        Tesselator var4 = Tesselator.getInstance();
        BufferBuilder var5 = var4.getBuffer();
        float var6 = 0.0F;
        MapRenderer.getTextureManager(this.renderer).bind(this.currentTexture);
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(1, 771, 0, 1);
        GlStateManager.disableAlphaTest();
        var5.begin();
        var5.vertex(var2 + 0 + var6, var3 + 128 - var6, -0.01F, 0.0, 1.0);
        var5.vertex(var2 + 128 - var6, var3 + 128 - var6, -0.01F, 1.0, 1.0);
        var5.vertex(var2 + 128 - var6, var3 + 0 + var6, -0.01F, 1.0, 0.0);
        var5.vertex(var2 + 0 + var6, var3 + 0 + var6, -0.01F, 0.0, 0.0);
        var4.end();
        GlStateManager.enableAlphaTest();
        GlStateManager.disableBlend();
        MapRenderer.getTextureManager(this.renderer).bind(MapRenderer.getIconTexture());
        int var7 = 0;

        for (MapDecoration var9 : this.mapData.decorations.values()) {
            if (!var1 || var9.getType() == 1) {
                GlStateManager.pushMatrix();
                GlStateManager.translatef(var2 + var9.getX() / 2.0F + 64.0F, var3 + var9.getY() / 2.0F + 64.0F, -0.02F);
                GlStateManager.rotatef(var9.getRotation() * 360 / 16.0F, 0.0F, 0.0F, 1.0F);
                GlStateManager.scalef(4.0F, 4.0F, 3.0F);
                GlStateManager.translatef(-0.125F, 0.125F, 0.0F);
                byte var10 = var9.getType();
                float var11 = (var10 % 4 + 0) / 4.0F;
                float var12 = (var10 / 4 + 0) / 4.0F;
                float var13 = (var10 % 4 + 1) / 4.0F;
                float var14 = (var10 / 4 + 1) / 4.0F;
                var5.begin();
                var5.vertex(-1.0, 1.0, var7 * 0.001F, var11, var12);
                var5.vertex(1.0, 1.0, var7 * 0.001F, var13, var12);
                var5.vertex(1.0, -1.0, var7 * 0.001F, var13, var14);
                var5.vertex(-1.0, -1.0, var7 * 0.001F, var11, var14);
                var4.end();
                GlStateManager.popMatrix();
                var7++;
            }
        }

        GlStateManager.pushMatrix();
        GlStateManager.translatef(0.0F, 0.0F, -0.04F);
        GlStateManager.scalef(1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }
}

