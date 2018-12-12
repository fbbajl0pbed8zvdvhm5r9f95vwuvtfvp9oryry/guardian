package net.minecraft.client.render.entity.layer;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.model.entity.PlayerModel;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class Deadmou5Layer extends EntityRenderLayer<ClientPlayerEntity, PlayerModel<ClientPlayerEntity>> {
    public Deadmou5Layer(EntityRenderLayerParent<ClientPlayerEntity, PlayerModel<ClientPlayerEntity>> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    public void render(ClientPlayerEntity clientPlayerEntity, float f, float g, float h, float i, float j, float k, float l) {
        if ("deadmau5".equals(clientPlayerEntity.getName().getString()) && clientPlayerEntity.hasSkinTexture() && !clientPlayerEntity.isInvisible()) {
            this.bindTexture(clientPlayerEntity.getSkinTextureLocation());

            for (int m = 0; m < 2; m++) {
                float n = MathHelper.m_0266501(h, clientPlayerEntity.lastYaw, clientPlayerEntity.yaw)
                    - MathHelper.m_0266501(h, clientPlayerEntity.lastBodyYaw, clientPlayerEntity.bodyYaw);
                float o = MathHelper.m_0266501(h, clientPlayerEntity.lastPitch, clientPlayerEntity.pitch);
                GlStateManager.pushMatrix();
                GlStateManager.rotatef(n, 0.0F, 1.0F, 0.0F);
                GlStateManager.rotatef(o, 1.0F, 0.0F, 0.0F);
                GlStateManager.translatef(0.375F * (m * 2 - 1), 0.0F, 0.0F);
                GlStateManager.translatef(0.0F, -0.375F, 0.0F);
                GlStateManager.rotatef(-o, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotatef(-n, 0.0F, 1.0F, 0.0F);
                float p = 1.3333334F;
                GlStateManager.scalef(1.3333334F, 1.3333334F, 1.3333334F);
                this.getModel().renderEars(0.0625F);
                GlStateManager.popMatrix();
            }
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }
}

