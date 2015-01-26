package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

@Environment(EnvType.CLIENT)
public class ItemInHandLayer implements EntityRenderLayer<LivingEntity> {
    private final LivingEntityRenderer<?> parent;

    public ItemInHandLayer(LivingEntityRenderer<?> livingEntityRenderer) {
        this.parent = livingEntityRenderer;
    }

    @Override
    public void render(LivingEntity livingEntity, float f, float g, float h, float i, float j, float k, float l) {
        ItemStack itemStack = livingEntity.getDisplayItemInHand();
        if (itemStack != null) {
            GlStateManager.pushMatrix();
            if (this.parent.getModel().isBaby) {
                float m = 0.5F;
                GlStateManager.translatef(0.0F, 0.625F, 0.0F);
                GlStateManager.rotatef(-20.0F, -1.0F, 0.0F, 0.0F);
                GlStateManager.scalef(m, m, m);
            }

            ((HumanoidModel)this.parent.getModel()).translateRightArm(0.0625F);
            GlStateManager.translatef(-0.0625F, 0.4375F, 0.0625F);
            if (livingEntity instanceof PlayerEntity && ((PlayerEntity)livingEntity).fishingBobber != null) {
                itemStack = new ItemStack(Items.FISHING_ROD, 0);
            }

            Item item = itemStack.getItem();
            Minecraft minecraft = Minecraft.getInstance();
            if (item instanceof BlockItem && Block.byItem(item).getRenderType() == 2) {
                GlStateManager.translatef(0.0F, 0.1875F, -0.3125F);
                GlStateManager.rotatef(20.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotatef(45.0F, 0.0F, 1.0F, 0.0F);
                float n = 0.375F;
                GlStateManager.scalef(-n, -n, n);
            }

            if (livingEntity.isSneaking()) {
                GlStateManager.translatef(0.0F, 0.203125F, 0.0F);
            }

            minecraft.getItemInHandRenderer().render(livingEntity, itemStack, ModelTransformations.Type.THIRD_PERSON);
            GlStateManager.popMatrix();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

