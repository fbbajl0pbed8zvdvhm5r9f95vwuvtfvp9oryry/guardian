package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Identifier;
import net.minecraft.world.map.SavedMapData;
import net.minecraft.world.map.SavedMapData__Decoration;
import org.lwjgl.opengl.GL11;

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
        Tesselator var4 = Tesselator.INSTANCE;
        float var5 = 0.0F;
        MapRenderer.getTextureManager(this.renderer).bind(this.currentTexture);
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(1, 771, 0, 1);
        GlStateManager.disableAlphaTest();
        var4.begin();
        var4.vertex(var2 + 0 + var5, var3 + 128 - var5, -0.01F, 0.0, 1.0);
        var4.vertex(var2 + 128 - var5, var3 + 128 - var5, -0.01F, 1.0, 1.0);
        var4.vertex(var2 + 128 - var5, var3 + 0 + var5, -0.01F, 1.0, 0.0);
        var4.vertex(var2 + 0 + var5, var3 + 0 + var5, -0.01F, 0.0, 0.0);
        var4.end();
        GlStateManager.enableAlphaTest();
        GlStateManager.disableBlend();
        MapRenderer.getTextureManager(this.renderer).bind(MapRenderer.getIconTexture());
        int var6 = 0;

        for (SavedMapData__Decoration var8 : this.mapData.decorations.values()) {
            if (!var1 || var8.type == 1) {
                GL11.glPushMatrix();
                GL11.glTranslatef(var2 + var8.x / 2.0F + 64.0F, var3 + var8.z / 2.0F + 64.0F, -0.02F);
                GL11.glRotatef(var8.rotation * 360 / 16.0F, 0.0F, 0.0F, 1.0F);
                GL11.glScalef(4.0F, 4.0F, 3.0F);
                GL11.glTranslatef(-0.125F, 0.125F, 0.0F);
                byte var9 = var8.type;
                float var10 = (var9 % 4 + 0) / 4.0F;
                float var11 = (var9 / 4 + 0) / 4.0F;
                float var12 = (var9 % 4 + 1) / 4.0F;
                float var13 = (var9 / 4 + 1) / 4.0F;
                var4.begin();
                var4.vertex(-1.0, 1.0, var6 * 0.001F, var10, var11);
                var4.vertex(1.0, 1.0, var6 * 0.001F, var12, var11);
                var4.vertex(1.0, -1.0, var6 * 0.001F, var12, var13);
                var4.vertex(-1.0, -1.0, var6 * 0.001F, var10, var13);
                var4.end();
                GL11.glPopMatrix();
                var6++;
            }
        }

        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, 0.0F, -0.04F);
        GL11.glScalef(1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
    }
}

