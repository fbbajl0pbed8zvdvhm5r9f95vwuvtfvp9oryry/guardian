package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.Arm;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class ItemInHandLayer implements EntityRenderLayer<LivingEntity> {
    protected final LivingEntityRenderer<?> parent;

    public ItemInHandLayer(LivingEntityRenderer<?> livingEntityRenderer) {
        this.parent = livingEntityRenderer;
    }

    @Override
    public void render(LivingEntity livingEntity, float f, float g, float h, float i, float j, float k, float l) {
        boolean bl = livingEntity.getMainArm() == Arm.RIGHT;
        ItemStack itemStack = bl ? livingEntity.getItemInOffHand() : livingEntity.getItemInMainHand();
        ItemStack itemStack2 = bl ? livingEntity.getItemInMainHand() : livingEntity.getItemInOffHand();
        if (!itemStack.isEmpty() || !itemStack2.isEmpty()) {
            GlStateManager.m_55305366();
            if (this.parent.getModel().isBaby) {
                float m = 0.5F;
                GlStateManager.m_36201038(0.0F, 0.75F, 0.0F);
                GlStateManager.m_77345436(0.5F, 0.5F, 0.5F);
            }

            this.render(livingEntity, itemStack2, ModelTransformations.Type.THIRD_PERSON_RIGHT_HAND, Arm.RIGHT);
            this.render(livingEntity, itemStack, ModelTransformations.Type.THIRD_PERSON_LEFT_HAND, Arm.LEFT);
            GlStateManager.m_23590488();
        }
    }

    private void render(LivingEntity livingEntity, ItemStack itemStack, ModelTransformations.Type type, Arm arm) {
        if (!itemStack.isEmpty()) {
            GlStateManager.m_55305366();
            this.translateArm(arm);
            if (livingEntity.isSneaking()) {
                GlStateManager.m_36201038(0.0F, 0.2F, 0.0F);
            }

            GlStateManager.m_51248307(-90.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.m_51248307(180.0F, 0.0F, 1.0F, 0.0F);
            boolean bl = arm == Arm.LEFT;
            GlStateManager.m_36201038((bl ? -1 : 1) / 16.0F, 0.125F, -0.625F);
            Minecraft.getInstance().getItemInHandRenderer().render(livingEntity, itemStack, type, bl);
            GlStateManager.m_23590488();
        }
    }

    protected void translateArm(Arm arm) {
        ((HumanoidModel)this.parent.getModel()).translateArm(0.0625F, arm);
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

