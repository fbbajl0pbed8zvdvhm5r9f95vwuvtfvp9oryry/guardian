package net.minecraft.client.render.entity.feature;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.entity.IronGolemEntityRenderer;
import net.minecraft.client.render.entity.model.IronGolemEntityModel;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.entity.passive.IronGolemEntity;

@Environment(EnvType.CLIENT)
public class IronGolemFlowerFeatureRenderer implements FeatureRenderer {
    private final IronGolemEntityRenderer ironGolemRenderer;

    public IronGolemFlowerFeatureRenderer(IronGolemEntityRenderer var1) {
        this.ironGolemRenderer = var1;
    }

    public void render(IronGolemEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        if (var1.getLookingAtVillagerTicks() != 0) {
            BlockRenderManager var9 = MinecraftClient.getInstance().getBlockRenderManager();
            GlStateManager.enableRescaleNormal();
            GlStateManager.pushMatrix();
            GlStateManager.rotate(5.0F + 180.0F * ((IronGolemEntityModel)this.ironGolemRenderer.getModel()).field_1553.posX / (float) Math.PI, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.translate(-0.9375F, -0.625F, -0.9375F);
            float var10 = 0.5F;
            GlStateManager.scale(var10, -var10, var10);
            int var11 = var1.getLightmapCoordinates(var4);
            int var12 = var11 % 65536;
            int var13 = var11 / 65536;
            GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, var12 / 1.0F, var13 / 1.0F);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            this.ironGolemRenderer.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
            var9.renderBlockEntity(Blocks.RED_FLOWER.getDefaultState(), 1.0F);
            GlStateManager.popMatrix();
            GlStateManager.disableRescaleNormal();
        }
    }

    @Override
    public boolean combineTextures() {
        return false;
    }
}

