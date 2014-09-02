package net.minecraft.client.render.entity.feature;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;

@Environment(EnvType.CLIENT)
public class Deadmau5FeatureRenderer implements FeatureRenderer {
    private final PlayerEntityRenderer playerRenderer;

    public Deadmau5FeatureRenderer(PlayerEntityRenderer var1) {
        this.playerRenderer = var1;
    }

    public void render(AbstractClientPlayerEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        if (var1.getTranslationKey().equals("deadmau5") && var1.hasSkinTexture() && !var1.isInvisible()) {
            this.playerRenderer.bindTexture(var1.getCapeId());

            for (int var9 = 0; var9 < 2; var9++) {
                float var10 = var1.prevYaw + (var1.yaw - var1.prevYaw) * var4 - (var1.prevBodyYaw + (var1.bodyYaw - var1.prevBodyYaw) * var4);
                float var11 = var1.prevPitch + (var1.pitch - var1.prevPitch) * var4;
                GlStateManager.pushMatrix();
                GlStateManager.rotate(var10, 0.0F, 1.0F, 0.0F);
                GlStateManager.rotate(var11, 1.0F, 0.0F, 0.0F);
                GlStateManager.translate(0.375F * (var9 * 2 - 1), 0.0F, 0.0F);
                GlStateManager.translate(0.0F, -0.375F, 0.0F);
                GlStateManager.rotate(-var11, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotate(-var10, 0.0F, 1.0F, 0.0F);
                float var12 = 1.3333334F;
                GlStateManager.scale(var12, var12, var12);
                this.playerRenderer.getModel().renderEars(0.0625F);
                GlStateManager.popMatrix();
            }
        }
    }

    @Override
    public boolean combineTextures() {
        return true;
    }
}

