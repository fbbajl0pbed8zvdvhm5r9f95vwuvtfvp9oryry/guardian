package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerRenderer;
import net.minecraft.client.render.platform.GlStateManager;

@Environment(EnvType.CLIENT)
public class Deadmou5Layer implements EntityRenderLayer<ClientPlayerEntity> {
    private final PlayerRenderer parent;

    public Deadmou5Layer(PlayerRenderer playerRenderer) {
        this.parent = playerRenderer;
    }

    public void render(ClientPlayerEntity clientPlayerEntity, float f, float g, float h, float i, float j, float k, float l) {
        if ("deadmau5".equals(clientPlayerEntity.getName().getString()) && clientPlayerEntity.hasSkinTexture() && !clientPlayerEntity.isInvisible()) {
            this.parent.bindTexture(clientPlayerEntity.getSkinTextureLocation());

            for (int m = 0; m < 2; m++) {
                float n = clientPlayerEntity.lastYaw
                    + (clientPlayerEntity.yaw - clientPlayerEntity.lastYaw) * h
                    - (clientPlayerEntity.lastBodyYaw + (clientPlayerEntity.bodyYaw - clientPlayerEntity.lastBodyYaw) * h);
                float o = clientPlayerEntity.lastPitch + (clientPlayerEntity.pitch - clientPlayerEntity.lastPitch) * h;
                GlStateManager.pushMatrix();
                GlStateManager.rotatef(n, 0.0F, 1.0F, 0.0F);
                GlStateManager.rotatef(o, 1.0F, 0.0F, 0.0F);
                GlStateManager.translatef(0.375F * (m * 2 - 1), 0.0F, 0.0F);
                GlStateManager.translatef(0.0F, -0.375F, 0.0F);
                GlStateManager.rotatef(-o, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotatef(-n, 0.0F, 1.0F, 0.0F);
                float p = 1.3333334F;
                GlStateManager.scalef(1.3333334F, 1.3333334F, 1.3333334F);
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

