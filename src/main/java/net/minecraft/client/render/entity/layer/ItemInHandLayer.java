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
import net.minecraft.item.UseAction;

@Environment(EnvType.CLIENT)
public class ItemInHandLayer implements EntityRenderLayer {
    private final LivingEntityRenderer parent;
    private static float f_12364192 = 0.0F;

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

            ((HumanoidModel)this.parent.getModel()).rightArm.transform(0.0625F);
            GlStateManager.translatef(-0.0625F, 0.4375F, 0.0625F);
            UseAction var15 = null;
            boolean var11 = false;
            if (var1 instanceof PlayerEntity) {
                PlayerEntity var12 = (PlayerEntity)var1;
                if (var12.fishingBobber != null) {
                    var9 = new ItemStack(Items.STICK);
                }

                if (var12.getItemUseTimer() > 0) {
                    var15 = var9.getUseAction();
                    var11 = true;
                }
            }

            Item var16 = var9.getItem();
            Minecraft var13 = Minecraft.getInstance();
            if (var16 instanceof BlockItem && var13.getBlockRenderDispatcher().isItem3d(Block.byItem(var16), var9.getMetadata())) {
                GlStateManager.translatef(0.0F, 0.1875F, -0.3125F);
                GlStateManager.rotatef(20.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotatef(45.0F, 0.0F, 1.0F, 0.0F);
                float var19 = 0.375F;
                GlStateManager.scalef(-var19, -var19, var19);
            } else if (var16 == Items.BOW) {
                GlStateManager.translatef(0.0F, 0.125F, 0.3125F);
                GlStateManager.rotatef(-20.0F, 0.0F, 1.0F, 0.0F);
                float var14 = 0.625F;
                GlStateManager.scalef(var14, -var14, var14);
                GlStateManager.rotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else if (var16.isHandheld()) {
                if (var16.shouldRotate()) {
                    GlStateManager.translatef(0.0F, -0.1875F, 0.0F);
                }

                if (var11 && var15 == UseAction.BLOCK) {
                    GlStateManager.translatef(0.05F, 0.0F, -0.1F);
                    GlStateManager.rotatef(-50.0F, 0.0F, 1.0F, 0.0F);
                    GlStateManager.rotatef(-10.0F, 1.0F, 0.0F, 0.0F);
                    GlStateManager.rotatef(-60.0F, 0.0F, 0.0F, 1.0F);
                }

                this.parent.glTranslate();
                float var17 = 0.625F;
                GlStateManager.scalef(var17, -var17, var17);
                GlStateManager.rotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else {
                GlStateManager.translatef(0.0F, 0.1875F, -0.375F);
                float var18 = 0.375F;
                GlStateManager.scalef(var18, var18, var18);
                GlStateManager.rotatef(190.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotatef(45.0F, 0.0F, 1.0F, 0.0F);
            }

            var13.getItemInHandRenderer().render(var1, var9, ModelTransformations__Type.THIRD_PERSON);
            GlStateManager.popMatrix();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

