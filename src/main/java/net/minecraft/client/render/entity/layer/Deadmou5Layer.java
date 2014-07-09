package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerRenderer;
import net.minecraft.client.render.platform.GlStateManager;

@Environment(EnvType.CLIENT)
public class Deadmou5Layer implements EntityRenderLayer {
    private final PlayerRenderer parent;

    public Deadmou5Layer(PlayerRenderer var1) {
        this.parent = var1;
    }

    public void render(ClientPlayerEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        if (var1.getName().equals("deadmau5") && var1.hasSkinTexture() && !var1.isInvisible()) {
            this.parent.bindTexture(var1.getSkinTextureLocation());

            for (int var9 = 0; var9 < 2; var9++) {
                float var10 = var1.lastYaw + (var1.yaw - var1.lastYaw) * var4 - (var1.lastBodyYaw + (var1.bodyYaw - var1.lastBodyYaw) * var4);
                float var11 = var1.lastPitch + (var1.pitch - var1.lastPitch) * var4;
                GlStateManager.pushMatrix();
                GlStateManager.rotatef(var10, 0.0F, 1.0F, 0.0F);
                GlStateManager.rotatef(var11, 1.0F, 0.0F, 0.0F);
                GlStateManager.translatef(0.375F * (var9 * 2 - 1), 0.0F, 0.0F);
                GlStateManager.translatef(0.0F, -0.375F, 0.0F);
                GlStateManager.rotatef(-var11, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotatef(-var10, 0.0F, 1.0F, 0.0F);
                float var12 = 1.3333334F;
                GlStateManager.scalef(var12, var12, var12);
                this.parent.getModel().renderEars(0.0625F);
                GlStateManager.popMatrix();
            }
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }
}

