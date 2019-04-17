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

@Environment(EnvType.CLIENT)
public class C_99373579 extends EntityRenderLayer<C_39394311, C_84763372<C_39394311>> {
    public C_99373579(EntityRenderLayerParent<C_39394311, C_84763372<C_39394311>> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    public void m_63018299(C_39394311 c_39394311, float f, float g, float h, float i, float j, float k, float l) {
        ItemStack itemStack = c_39394311.getEquipment(EquipmentSlot.MAIN_HAND);
        if (!itemStack.isEmpty()) {
            boolean bl = c_39394311.isSleeping();
            boolean bl2 = c_39394311.isBaby();
            GlStateManager.pushMatrix();
            if (bl2) {
                float m = 0.75F;
                GlStateManager.scale(0.75F, 0.75F, 0.75F);
                GlStateManager.translate(0.0F, 8.0F * l, 3.35F * l);
            }

            GlStateManager.translate(this.getModel().f_98017839.x / 16.0F, this.getModel().f_98017839.y / 16.0F, this.getModel().f_98017839.z / 16.0F);
            float n = c_39394311.m_44641234(h) * (180.0F / (float)Math.PI);
            GlStateManager.rotate(n, 0.0F, 0.0F, 1.0F);
            GlStateManager.rotate(j, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(k, 1.0F, 0.0F, 0.0F);
            if (c_39394311.isBaby()) {
                if (bl) {
                    GlStateManager.translate(0.4F, 0.26F, 0.15F);
                } else {
                    GlStateManager.translate(0.06F, 0.26F, -0.5F);
                }
            } else if (bl) {
                GlStateManager.translate(0.46F, 0.26F, 0.22F);
            } else {
                GlStateManager.translate(0.06F, 0.27F, -0.5F);
            }

            GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
            if (bl) {
                GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
            }

            Minecraft.getInstance().getItemRenderer().renderItemInHand(itemStack, c_39394311, ModelTransformations.Type.GROUND, false);
            GlStateManager.popMatrix();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

