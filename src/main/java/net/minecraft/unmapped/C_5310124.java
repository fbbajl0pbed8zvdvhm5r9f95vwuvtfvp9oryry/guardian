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
public class C_5310124 extends EntityRenderLayer<C_6710431, C_9183063<C_6710431>> {
    public C_5310124(EntityRenderLayerParent<C_6710431, C_9183063<C_6710431>> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    public void render(C_6710431 c_6710431, float f, float g, float h, float i, float j, float k, float l) {
        ItemStack itemStack = c_6710431.getEquipment(EquipmentSlot.MAIN_HAND);
        if (!itemStack.isEmpty()) {
            boolean bl = c_6710431.isSleeping();
            boolean bl2 = c_6710431.isBaby();
            GlStateManager.pushMatrix();
            if (bl2) {
                float m = 0.75F;
                GlStateManager.scalef(0.75F, 0.75F, 0.75F);
                GlStateManager.translatef(0.0F, 8.0F * l, 3.35F * l);
            }

            GlStateManager.translatef(this.getModel().f_1547975.x / 16.0F, this.getModel().f_1547975.y / 16.0F, this.getModel().f_1547975.z / 16.0F);
            float n = c_6710431.m_0745143(h) * (180.0F / (float)Math.PI);
            GlStateManager.rotatef(n, 0.0F, 0.0F, 1.0F);
            GlStateManager.rotatef(j, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotatef(k, 1.0F, 0.0F, 0.0F);
            if (c_6710431.isBaby()) {
                if (bl) {
                    GlStateManager.translatef(0.4F, 0.26F, 0.15F);
                } else {
                    GlStateManager.translatef(0.06F, 0.26F, -0.5F);
                }
            } else if (bl) {
                GlStateManager.translatef(0.46F, 0.26F, 0.22F);
            } else {
                GlStateManager.translatef(0.06F, 0.27F, -0.5F);
            }

            GlStateManager.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
            if (bl) {
                GlStateManager.rotatef(90.0F, 0.0F, 0.0F, 1.0F);
            }

            Minecraft.getInstance().getItemRenderer().renderItemInHand(itemStack, c_6710431, ModelTransformations.Type.GROUND, false);
            GlStateManager.popMatrix();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

