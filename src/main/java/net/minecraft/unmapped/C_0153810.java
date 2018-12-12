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
public class C_0153810 extends EntityRenderLayer<C_5999260, C_7387076<C_5999260>> {
    public C_0153810(EntityRenderLayerParent<C_5999260, C_7387076<C_5999260>> entityRenderLayerParent) {
        super(entityRenderLayerParent);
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
            Minecraft.getInstance().getItemRenderer().renderItemInHand(itemStack, c_5999260, ModelTransformations.Type.GROUND, false);
            GlStateManager.popMatrix();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

