package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.model.PlayerModelPart;
import net.minecraft.client.render.model.entity.ElytraModel;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class ElytraLayer implements EntityRenderLayer<LivingEntity> {
    private static final Identifier ELYTRA_LOCATION = new Identifier("textures/entity/elytra.png");
    protected final LivingEntityRenderer<?> renderer;
    private final ElytraModel model = new ElytraModel();

    public ElytraLayer(LivingEntityRenderer<?> livingEntityRenderer) {
        this.renderer = livingEntityRenderer;
    }

    @Override
    public void render(LivingEntity livingEntity, float f, float g, float h, float i, float j, float k, float l) {
        ItemStack itemStack = livingEntity.getEquipment(EquipmentSlot.CHEST);
        if (itemStack.getItem() == Items.ELYTRA) {
            GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
            if (livingEntity instanceof ClientPlayerEntity) {
                ClientPlayerEntity clientPlayerEntity = (ClientPlayerEntity)livingEntity;
                if (clientPlayerEntity.canRenderElytraTexture() && clientPlayerEntity.getElytraTexture() != null) {
                    this.renderer.bindTexture(clientPlayerEntity.getElytraTexture());
                } else if (clientPlayerEntity.hasInfo()
                    && clientPlayerEntity.getCapeTextureLocation() != null
                    && clientPlayerEntity.isModelPartVisible(PlayerModelPart.CAPE)) {
                    this.renderer.bindTexture(clientPlayerEntity.getCapeTextureLocation());
                } else {
                    this.renderer.bindTexture(ELYTRA_LOCATION);
                }
            } else {
                this.renderer.bindTexture(ELYTRA_LOCATION);
            }

            GlStateManager.m_55305366();
            GlStateManager.m_36201038(0.0F, 0.0F, 0.125F);
            this.model.setupAnimation(f, g, i, j, k, l, livingEntity);
            this.model.render(livingEntity, f, g, i, j, k, l);
            if (itemStack.hasEnchantments()) {
                AbstractArmorLayer.renderEnchantmentGlint(this.renderer, livingEntity, this.model, f, g, h, i, j, k, l);
            }

            GlStateManager.disableBlend();
            GlStateManager.m_23590488();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

