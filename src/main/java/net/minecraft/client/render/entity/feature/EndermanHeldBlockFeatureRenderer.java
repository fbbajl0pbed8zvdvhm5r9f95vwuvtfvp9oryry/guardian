package net.minecraft.client.render.entity.feature;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.entity.EndermanEntityRenderer;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.entity.mob.EndermanEntity;

@Environment(EnvType.CLIENT)
public class EndermanHeldBlockFeatureRenderer implements FeatureRenderer {
    private final EndermanEntityRenderer endermanRenderer;

    public EndermanHeldBlockFeatureRenderer(EndermanEntityRenderer var1) {
        this.endermanRenderer = var1;
    }

    public void render(EndermanEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        BlockState var9 = var1.getCarriedBlock();
        if (var9.getBlock().getMaterial() != Material.AIR) {
            BlockRenderManager var10 = MinecraftClient.getInstance().getBlockRenderManager();
            GlStateManager.enableRescaleNormal();
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0F, 0.6875F, -0.75F);
            GlStateManager.rotate(20.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(45.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.translate(0.25F, 0.1875F, 0.25F);
            float var11 = 0.5F;
            GlStateManager.scale(-var11, -var11, var11);
            int var12 = var1.getLightmapCoordinates(var4);
            int var13 = var12 % 65536;
            int var14 = var12 / 65536;
            GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, var13 / 1.0F, var14 / 1.0F);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            this.endermanRenderer.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
            var10.renderBlockEntity(var9, 1.0F);
            GlStateManager.popMatrix();
            GlStateManager.disableRescaleNormal();
        }
    }

    @Override
    public boolean combineTextures() {
        return false;
    }
}

