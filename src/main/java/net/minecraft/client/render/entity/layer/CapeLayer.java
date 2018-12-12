package net.minecraft.client.render.entity.layer;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.model.PlayerModelPart;
import net.minecraft.client.render.model.entity.PlayerModel;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class CapeLayer extends EntityRenderLayer<ClientPlayerEntity, PlayerModel<ClientPlayerEntity>> {
    public CapeLayer(EntityRenderLayerParent<ClientPlayerEntity, PlayerModel<ClientPlayerEntity>> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    public void render(ClientPlayerEntity clientPlayerEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (clientPlayerEntity.hasInfo()
            && !clientPlayerEntity.isInvisible()
            && clientPlayerEntity.isModelPartVisible(PlayerModelPart.CAPE)
            && clientPlayerEntity.getCapeTextureLocation() != null) {
            ItemStack itemStack = clientPlayerEntity.getEquipment(EquipmentSlot.CHEST);
            if (itemStack.getItem() != Items.ELYTRA) {
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                this.bindTexture(clientPlayerEntity.getCapeTextureLocation());
                GlStateManager.pushMatrix();
                GlStateManager.translate(0.0F, 0.0F, 0.125F);
                double d = MathHelper.m_23874002(h, clientPlayerEntity.lastCapeX, clientPlayerEntity.capeX)
                    - MathHelper.m_23874002(h, clientPlayerEntity.lastX, clientPlayerEntity.x);
                double e = MathHelper.m_23874002(h, clientPlayerEntity.lastCapeY, clientPlayerEntity.capeY)
                    - MathHelper.m_23874002(h, clientPlayerEntity.lastY, clientPlayerEntity.y);
                double m = MathHelper.m_23874002(h, clientPlayerEntity.lastCapeZ, clientPlayerEntity.capeZ)
                    - MathHelper.m_23874002(h, clientPlayerEntity.lastZ, clientPlayerEntity.z);
                float n = clientPlayerEntity.lastBodyYaw + (clientPlayerEntity.bodyYaw - clientPlayerEntity.lastBodyYaw);
                double o = MathHelper.sin(n * (float) (Math.PI / 180.0));
                double p = -MathHelper.cos(n * (float) (Math.PI / 180.0));
                float q = (float)e * 10.0F;
                q = MathHelper.clamp(q, -6.0F, 32.0F);
                float r = (float)(d * o + m * p) * 100.0F;
                r = MathHelper.clamp(r, 0.0F, 150.0F);
                float s = (float)(d * p - m * o) * 100.0F;
                s = MathHelper.clamp(s, -20.0F, 20.0F);
                if (r < 0.0F) {
                    r = 0.0F;
                }

                float t = MathHelper.m_59757993(h, clientPlayerEntity.lastBob, clientPlayerEntity.bob);
                q += MathHelper.sin(MathHelper.m_59757993(h, clientPlayerEntity.lastWalkDistance, clientPlayerEntity.walkDistance) * 6.0F) * 32.0F * t;
                if (clientPlayerEntity.isSneaking()) {
                    q += 25.0F;
                }

                GlStateManager.rotate(6.0F + r / 2.0F + q, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotate(s / 2.0F, 0.0F, 0.0F, 1.0F);
                GlStateManager.rotate(-s / 2.0F, 0.0F, 1.0F, 0.0F);
                GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
                this.getModel().renderCape(0.0625F);
                GlStateManager.popMatrix();
            }
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

