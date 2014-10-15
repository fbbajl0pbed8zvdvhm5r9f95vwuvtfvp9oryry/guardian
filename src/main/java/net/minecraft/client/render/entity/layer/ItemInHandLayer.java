package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.model.block.ModelTransformations__Type;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

@Environment(EnvType.CLIENT)
public class ItemInHandLayer implements EntityRenderLayer {
    private final LivingEntityRenderer parent;

    public ItemInHandLayer(LivingEntityRenderer var1) {
        this.parent = var1;
    }

    @Override
    public void render(LivingEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        ItemStack var9 = var1.getDisplayItemInHand();
        if (var9 != null) {
            GlStateManager.pushMatrix();
            if (this.parent.getModel().isBaby) {
                float var10 = 0.5F;
                GlStateManager.translatef(0.0F, 0.625F, 0.0F);
                GlStateManager.rotatef(-20.0F, -1.0F, 0.0F, 0.0F);
                GlStateManager.scalef(var10, var10, var10);
            }

            ((HumanoidModel)this.parent.getModel()).translateRightArm(0.0625F);
            GlStateManager.translatef(-0.0625F, 0.4375F, 0.0625F);
            if (var1 instanceof PlayerEntity && ((PlayerEntity)var1).fishingBobber != null) {
                var9 = new ItemStack(Items.FISHING_ROD, 0);
            }

            Item var13 = var9.getItem();
            Minecraft var11 = Minecraft.getInstance();
            if (var13 instanceof BlockItem && Block.byItem(var13).getRenderType() == 2) {
                GlStateManager.translatef(0.0F, 0.1875F, -0.3125F);
                GlStateManager.rotatef(20.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotatef(45.0F, 0.0F, 1.0F, 0.0F);
                float var12 = 0.375F;
                GlStateManager.scalef(-var12, -var12, var12);
            }

            if (var1.isSneaking()) {
                GlStateManager.translatef(0.0F, 0.203125F, 0.0F);
            }

            var11.getItemInHandRenderer().render(var1, var9, ModelTransformations__Type.THIRD_PERSON);
            GlStateManager.popMatrix();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

