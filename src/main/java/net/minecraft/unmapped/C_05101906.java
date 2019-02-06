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
import net.minecraft.client.render.model.entity.VillagerModel;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class C_05101906<T extends LivingEntity> extends EntityRenderLayer<T, VillagerModel<T>> {
    private final ItemRenderer f_17058703 = Minecraft.getInstance().getItemRenderer();

    public C_05101906(EntityRenderLayerParent<T, VillagerModel<T>> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    public void m_17790033(T livingEntity, float f, float g, float h, float i, float j, float k, float l) {
        ItemStack itemStack = livingEntity.getEquipment(EquipmentSlot.MAIN_HAND);
        if (!itemStack.isEmpty()) {
            Item item = itemStack.getItem();
            Block block = Block.byItem(item);
            GlStateManager.pushMatrix();
            boolean bl = this.f_17058703.isGui3d(itemStack) && block.getRenderLayer() == BlockLayer.TRANSLUCENT;
            if (bl) {
                GlStateManager.depthMask(false);
            }

            GlStateManager.translate(0.0F, 0.4F, -0.4F);
            GlStateManager.rotate(180.0F, 1.0F, 0.0F, 0.0F);
            this.f_17058703.renderItemInHand(itemStack, livingEntity, ModelTransformations.Type.GROUND, false);
            if (bl) {
                GlStateManager.depthMask(true);
            }

            GlStateManager.popMatrix();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

