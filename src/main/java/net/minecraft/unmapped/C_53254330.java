package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.layer.EntityRenderLayer;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.Arm;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_53254330 implements EntityRenderLayer<LivingEntity> {
    protected final LivingEntityRenderer<?> f_28148015;
    private final ItemRenderer f_48103794;

    public C_53254330(LivingEntityRenderer<?> livingEntityRenderer) {
        this.f_28148015 = livingEntityRenderer;
        this.f_48103794 = Minecraft.getInstance().getItemRenderer();
    }

    @Override
    public void render(LivingEntity livingEntity, float f, float g, float h, float i, float j, float k, float l) {
        boolean bl = livingEntity.getMainArm() == Arm.RIGHT;
        ItemStack itemStack = bl ? livingEntity.getItemInOffHand() : livingEntity.getItemInMainHand();
        ItemStack itemStack2 = bl ? livingEntity.getItemInMainHand() : livingEntity.getItemInOffHand();
        if (!itemStack.isEmpty() || !itemStack2.isEmpty()) {
            this.m_12095862(livingEntity, itemStack2);
        }
    }

    private void m_12095862(LivingEntity livingEntity, ItemStack itemStack) {
        if (!itemStack.isEmpty()) {
            if (!itemStack.isEmpty()) {
                Item item = itemStack.getItem();
                Block block = Block.byItem(item);
                GlStateManager.m_55305366();
                boolean bl = this.f_48103794.isGui3d(itemStack) && block.getRenderLayer() == BlockLayer.TRANSLUCENT;
                if (bl) {
                    GlStateManager.depthMask(false);
                }

                float f = 1.0F;
                float g = -1.0F;
                float h = MathHelper.abs(livingEntity.pitch) / 60.0F;
                if (livingEntity.pitch < 0.0F) {
                    GlStateManager.m_36201038(0.0F, 1.0F - h * 0.5F, -1.0F + h * 0.5F);
                } else {
                    GlStateManager.m_36201038(0.0F, 1.0F + h * 0.8F, -1.0F + h * 0.2F);
                }

                this.f_48103794.renderItemInHand(itemStack, livingEntity, ModelTransformations.Type.GROUND, false);
                if (bl) {
                    GlStateManager.depthMask(true);
                }

                GlStateManager.m_23590488();
            }
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

