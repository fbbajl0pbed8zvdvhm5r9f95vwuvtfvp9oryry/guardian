package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerRenderer;
import net.minecraft.client.render.model.PlayerModelPart;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class CapeLayer implements EntityRenderLayer<ClientPlayerEntity> {
    private final PlayerRenderer parent;

    public CapeLayer(PlayerRenderer playerRenderer) {
        this.parent = playerRenderer;
    }

    public void render(ClientPlayerEntity clientPlayerEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (clientPlayerEntity.hasInfo()
            && !clientPlayerEntity.isInvisible()
            && clientPlayerEntity.isModelPartVisible(PlayerModelPart.CAPE)
            && clientPlayerEntity.getCapeTextureLocation() != null) {
            ItemStack itemStack = clientPlayerEntity.getEquipment(EquipmentSlot.CHEST);
            if (itemStack.getItem() != Items.ELYTRA) {
                GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
                this.parent.bindTexture(clientPlayerEntity.getCapeTextureLocation());
                GlStateManager.m_55305366();
                GlStateManager.m_36201038(0.0F, 0.0F, 0.125F);
                double d = clientPlayerEntity.lastCapeX
                    + (clientPlayerEntity.capeX - clientPlayerEntity.lastCapeX) * h
                    - (clientPlayerEntity.lastX + (clientPlayerEntity.x - clientPlayerEntity.lastX) * h);
                double e = clientPlayerEntity.lastCapeY
                    + (clientPlayerEntity.capeY - clientPlayerEntity.lastCapeY) * h
                    - (clientPlayerEntity.lastY + (clientPlayerEntity.y - clientPlayerEntity.lastY) * h);
                double m = clientPlayerEntity.lastCapeZ
                    + (clientPlayerEntity.capeZ - clientPlayerEntity.lastCapeZ) * h
                    - (clientPlayerEntity.lastZ + (clientPlayerEntity.z - clientPlayerEntity.lastZ) * h);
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

                float t = clientPlayerEntity.lastBob + (clientPlayerEntity.bob - clientPlayerEntity.lastBob) * h;
                q += MathHelper.sin((clientPlayerEntity.lastWalkDistance + (clientPlayerEntity.walkDistance - clientPlayerEntity.lastWalkDistance) * h) * 6.0F)
                    * 32.0F
                    * t;
                if (clientPlayerEntity.isSneaking()) {
                    q += 25.0F;
                }

                GlStateManager.m_51248307(6.0F + r / 2.0F + q, 1.0F, 0.0F, 0.0F);
                GlStateManager.m_51248307(s / 2.0F, 0.0F, 0.0F, 1.0F);
                GlStateManager.m_51248307(-s / 2.0F, 0.0F, 1.0F, 0.0F);
                GlStateManager.m_51248307(180.0F, 0.0F, 1.0F, 0.0F);
                this.parent.getModel().renderCape(0.0625F);
                GlStateManager.m_23590488();
            }
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

