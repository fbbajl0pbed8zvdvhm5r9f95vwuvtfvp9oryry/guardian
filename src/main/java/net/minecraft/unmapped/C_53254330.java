package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.entity.layer.EntityRenderLayer;
import net.minecraft.client.render.entity.layer.EntityRenderLayerParent;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.model.entity.DolphinModel;
import net.minecraft.entity.living.Arm;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.water.DolphinEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_53254330 extends EntityRenderLayer<DolphinEntity, DolphinModel<DolphinEntity>> {
    private final ItemRenderer f_48103794 = Minecraft.getInstance().getItemRenderer();

    public C_53254330(EntityRenderLayerParent<DolphinEntity, DolphinModel<DolphinEntity>> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    public void m_03684148(DolphinEntity dolphinEntity, float f, float g, float h, float i, float j, float k, float l) {
        boolean bl = dolphinEntity.getMainArm() == Arm.RIGHT;
        ItemStack itemStack = bl ? dolphinEntity.getItemInOffHand() : dolphinEntity.getItemInMainHand();
        ItemStack itemStack2 = bl ? dolphinEntity.getItemInMainHand() : dolphinEntity.getItemInOffHand();
        if (!itemStack.isEmpty() || !itemStack2.isEmpty()) {
            this.m_12095862(dolphinEntity, itemStack2);
        }
    }

    private void m_12095862(LivingEntity livingEntity, ItemStack itemStack) {
        if (!itemStack.isEmpty()) {
            if (!itemStack.isEmpty()) {
                Item item = itemStack.getItem();
                Block block = Block.byItem(item);
                GlStateManager.pushMatrix();
                boolean bl = this.f_48103794.isGui3d(itemStack) && block.getRenderLayer() == BlockLayer.TRANSLUCENT;
                if (bl) {
                    GlStateManager.depthMask(false);
                }

                float f = 1.0F;
                float g = -1.0F;
                float h = MathHelper.abs(livingEntity.pitch) / 60.0F;
                if (livingEntity.pitch < 0.0F) {
                    GlStateManager.translate(0.0F, 1.0F - h * 0.5F, -1.0F + h * 0.5F);
                } else {
                    GlStateManager.translate(0.0F, 1.0F + h * 0.8F, -1.0F + h * 0.2F);
                }

                this.f_48103794.renderItemInHand(itemStack, livingEntity, ModelTransformations.Type.GROUND, false);
                if (bl) {
                    GlStateManager.depthMask(true);
                }

                GlStateManager.popMatrix();
            }
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

