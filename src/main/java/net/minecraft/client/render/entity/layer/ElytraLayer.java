package net.minecraft.client.render.entity.layer;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.PlayerModelPart;
import net.minecraft.client.render.model.entity.ElytraModel;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class ElytraLayer<T extends LivingEntity, M extends Model<T>> extends EntityRenderLayer<T, M> {
    private static final Identifier ELYTRA_LOCATION = new Identifier("textures/entity/elytra.png");
    private final ElytraModel<T> model = new ElytraModel<>();

    public ElytraLayer(EntityRenderLayerParent<T, M> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    public void render(T livingEntity, float f, float g, float h, float i, float j, float k, float l) {
        ItemStack itemStack = livingEntity.getEquipment(EquipmentSlot.CHEST);
        if (itemStack.getItem() == Items.ELYTRA) {
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
            if (livingEntity instanceof ClientPlayerEntity) {
                ClientPlayerEntity clientPlayerEntity = (ClientPlayerEntity)livingEntity;
                if (clientPlayerEntity.canRenderElytraTexture() && clientPlayerEntity.getElytraTexture() != null) {
                    this.bindTexture(clientPlayerEntity.getElytraTexture());
                } else if (clientPlayerEntity.hasInfo()
                    && clientPlayerEntity.getCapeTextureLocation() != null
                    && clientPlayerEntity.isModelPartVisible(PlayerModelPart.CAPE)) {
                    this.bindTexture(clientPlayerEntity.getCapeTextureLocation());
                } else {
                    this.bindTexture(ELYTRA_LOCATION);
                }
            } else {
                this.bindTexture(ELYTRA_LOCATION);
            }

            GlStateManager.pushMatrix();
            GlStateManager.translatef(0.0F, 0.0F, 0.125F);
            this.model.setup(livingEntity, f, g, i, j, k, l);
            this.model.render(livingEntity, f, g, i, j, k, l);
            if (itemStack.hasEnchantments()) {
                AbstractArmorLayer.renderEnchantmentGlint(this::bindTexture, livingEntity, this.model, f, g, h, i, j, k, l);
            }

            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

