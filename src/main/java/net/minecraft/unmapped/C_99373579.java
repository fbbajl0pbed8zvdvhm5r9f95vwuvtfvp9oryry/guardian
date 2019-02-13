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
            float m = -0.14F;
            float n = -0.7F;
            float o = 1.3F;
            if (bl2) {
                m = -0.01F;
                o = 1.355F;
                n = -0.37F;
                if (c_39394311.m_51714212()) {
                    o = 1.19F;
                    n = -0.4F;
                } else if (bl) {
                    m = 0.55F;
                    o = 1.5F;
                    n = 0.125F;
                } else if (c_39394311.m_16935265()) {
                    m = -0.08F;
                    o = 1.32F;
                }
            } else if (c_39394311.m_51714212()) {
                o = 0.9F;
                n = -0.52F;
            } else if (bl) {
                m = 0.6F;
                n = 0.0F;
                o = 1.5F;
            } else if (c_39394311.m_16935265()) {
                m = -0.225F;
                o = 1.25F;
            }

            if (c_39394311.m_58217862()) {
                o += c_39394311.m_75739102(h) / (bl2 ? 22 : 16);
            }

            GlStateManager.pushMatrix();
            GlStateManager.translate(m, o, n);
            GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
            if (bl) {
                GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
            }

            GlStateManager.rotate(c_39394311.m_44641234(h) * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
            Minecraft.getInstance().getItemRenderer().renderItemInHand(itemStack, c_39394311, ModelTransformations.Type.GROUND, false);
            GlStateManager.popMatrix();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

