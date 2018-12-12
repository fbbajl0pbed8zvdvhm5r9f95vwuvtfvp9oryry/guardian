package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.layer.EntityRenderLayer;
import net.minecraft.client.render.entity.layer.EntityRenderLayerParent;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_35403816 extends EntityRenderLayer<C_93955679, C_14883622<C_93955679>> {
    public C_35403816(EntityRenderLayerParent<C_93955679, C_14883622<C_93955679>> entityRenderLayerParent) {
        super(entityRenderLayerParent);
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

            GlStateManager.pushMatrix();
            GlStateManager.translate(0.1F, n, m);
            Minecraft.getInstance().getItemRenderer().renderItemInHand(itemStack, c_93955679, ModelTransformations.Type.GROUND, false);
            GlStateManager.popMatrix();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

