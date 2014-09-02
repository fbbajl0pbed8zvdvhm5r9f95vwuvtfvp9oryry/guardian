package net.minecraft.client.render.entity.feature;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.PlayerModelPart;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class CapeFeatureRenderer implements FeatureRenderer {
    private final PlayerEntityRenderer playerRenderer;

    public CapeFeatureRenderer(PlayerEntityRenderer var1) {
        this.playerRenderer = var1;
    }

    public void render(AbstractClientPlayerEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        if (var1.canRenderCapeTexture() && !var1.isInvisible() && var1.isPartVisible(PlayerModelPart.CAPE) && var1.getSkinId() != null) {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            this.playerRenderer.bindTexture(var1.getSkinId());
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0F, 0.0F, 0.125F);
            double var9 = var1.capeX + (var1.prevCapeX - var1.capeX) * var4 - (var1.prevX + (var1.x - var1.prevX) * var4);
            double var11 = var1.capeY + (var1.prevCapeY - var1.capeY) * var4 - (var1.prevY + (var1.y - var1.prevY) * var4);
            double var13 = var1.capeZ + (var1.prevCapeZ - var1.capeZ) * var4 - (var1.prevZ + (var1.z - var1.prevZ) * var4);
            float var15 = var1.prevBodyYaw + (var1.bodyYaw - var1.prevBodyYaw) * var4;
            double var16 = MathHelper.sin(var15 * (float) Math.PI / 180.0F);
            double var18 = -MathHelper.cos(var15 * (float) Math.PI / 180.0F);
            float var20 = (float)var11 * 10.0F;
            var20 = MathHelper.clamp(var20, -6.0F, 32.0F);
            float var21 = (float)(var9 * var16 + var13 * var18) * 100.0F;
            float var22 = (float)(var9 * var18 - var13 * var16) * 100.0F;
            if (var21 < 0.0F) {
                var21 = 0.0F;
            }

            float var23 = var1.prevStrideDistance + (var1.strideDistance - var1.prevStrideDistance) * var4;
            var20 += MathHelper.sin((var1.prevHorizontalSpeed + (var1.horizontalSpeed - var1.prevHorizontalSpeed) * var4) * 6.0F) * 32.0F * var23;
            if (var1.isSneaking()) {
                var20 += 25.0F;
            }

            GlStateManager.rotate(6.0F + var21 / 2.0F + var20, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(var22 / 2.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.rotate(-var22 / 2.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
            this.playerRenderer.getModel().renderCape(0.0625F);
            GlStateManager.popMatrix();
        }
    }

    @Override
    public boolean combineTextures() {
        return false;
    }
}

