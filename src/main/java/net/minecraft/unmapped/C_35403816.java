package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.layer.EntityRenderLayer;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_35403816 implements EntityRenderLayer<C_93955679> {
    protected final LivingEntityRenderer<?> f_00718297;
    private final ItemRenderer f_04535229;

    public C_35403816(LivingEntityRenderer<?> livingEntityRenderer) {
        this.f_00718297 = livingEntityRenderer;
        this.f_04535229 = Minecraft.getInstance().getItemRenderer();
    }

    public void m_60598228(C_93955679 c_93955679, float f, float g, float h, float i, float j, float k, float l) {
        ItemStack itemStack = c_93955679.getEquipment(EquipmentSlot.MAIN_HAND);
        if (c_93955679.m_76466718() && !itemStack.isEmpty() && !c_93955679.m_78087923()) {
            float m = -0.6F;
            float n = 1.4F;
            if (c_93955679.m_14149457()) {
                m -= 0.2F * MathHelper.sin(i * 0.6F) + 0.2F;
                n -= 0.09F * MathHelper.sin(i * 0.6F);
            }

            GlStateManager.m_55305366();
            GlStateManager.m_36201038(0.1F, n, m);
            this.f_04535229.renderItemInHand(itemStack, c_93955679, ModelTransformations.Type.GROUND, false);
            GlStateManager.m_23590488();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

