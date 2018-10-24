package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.layer.EntityRenderLayer;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_0153810 implements EntityRenderLayer<C_5999260> {
    protected final LivingEntityRenderer<?> f_5579053;
    private final ItemRenderer f_4617561;

    public C_0153810(LivingEntityRenderer<?> livingEntityRenderer) {
        this.f_5579053 = livingEntityRenderer;
        this.f_4617561 = Minecraft.getInstance().getItemRenderer();
    }

    public void render(C_5999260 c_5999260, float f, float g, float h, float i, float j, float k, float l) {
        ItemStack itemStack = c_5999260.getEquipment(EquipmentSlot.MAIN_HAND);
        if (c_5999260.m_3569526() && !itemStack.isEmpty() && !c_5999260.m_9307756()) {
            float m = -0.6F;
            float n = 1.4F;
            if (c_5999260.m_9037079()) {
                m -= 0.2F * MathHelper.sin(i * 0.6F) + 0.2F;
                n -= 0.09F * MathHelper.sin(i * 0.6F);
            }

            GlStateManager.pushMatrix();
            GlStateManager.translatef(0.1F, n, m);
            this.f_4617561.renderItemInHand(itemStack, c_5999260, ModelTransformations.Type.GROUND, false);
            GlStateManager.popMatrix();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

