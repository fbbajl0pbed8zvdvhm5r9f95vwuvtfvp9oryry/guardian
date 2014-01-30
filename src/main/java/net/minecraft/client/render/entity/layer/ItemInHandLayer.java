package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.UseAction;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ItemInHandLayer {
    private final LivingEntityRenderer parent;

    public ItemInHandLayer(LivingEntityRenderer var1) {
        this.parent = var1;
    }

    public void render(LivingEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        if (this.parent.getModel() instanceof HumanoidModel) {
            ItemStack var9 = var1.getDisplayItemInHand();
            if (var9 != null) {
                GL11.glPushMatrix();
                if (this.parent.getModel().isBaby) {
                    float var10 = 0.5F;
                    GL11.glTranslatef(0.0F, 0.625F, 0.0F);
                    GL11.glRotatef(-20.0F, -1.0F, 0.0F, 0.0F);
                    GL11.glScalef(var10, var10, var10);
                }

                ((HumanoidModel)this.parent.getModel()).rightArm.transform(0.0625F);
                GL11.glTranslatef(-0.0625F, 0.4375F, 0.0625F);
                UseAction var19 = null;
                boolean var11 = false;
                if (var1 instanceof PlayerEntity) {
                    PlayerEntity var12 = (PlayerEntity)var1;
                    if (var12.fishingBobber != null) {
                        var9 = new ItemStack(Items.STICK);
                    }

                    if (var12.getItemUseTimer() > 0) {
                        var19 = var9.getUseAction();
                        var11 = true;
                    }
                }

                Item var20 = var9.getItem();
                if (var20 instanceof BlockItem && BlockRenderDispatcher.isItem3d(Block.byItem(var20).getRenderType())) {
                    GL11.glTranslatef(0.0F, 0.1875F, -0.3125F);
                    GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
                    GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
                    float var23 = 0.375F;
                    GL11.glScalef(-var23, -var23, var23);
                } else if (var20 == Items.BOW) {
                    GL11.glTranslatef(0.0F, 0.125F, 0.3125F);
                    GL11.glRotatef(-20.0F, 0.0F, 1.0F, 0.0F);
                    float var13 = 0.625F;
                    GL11.glScalef(var13, -var13, var13);
                    GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                    GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
                } else if (var20.isHandheld()) {
                    if (var20.shouldRotate()) {
                        GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                        GL11.glTranslatef(0.0F, -0.125F, 0.0F);
                    }

                    if (var11 && var19 == UseAction.BLOCK) {
                        GL11.glTranslatef(0.05F, 0.0F, -0.1F);
                        GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
                        GL11.glRotatef(-10.0F, 1.0F, 0.0F, 0.0F);
                        GL11.glRotatef(-60.0F, 0.0F, 0.0F, 1.0F);
                    }

                    this.parent.glTranslate();
                    float var21 = 0.625F;
                    GL11.glScalef(var21, -var21, var21);
                    GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                    GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
                } else {
                    GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
                    float var22 = 0.375F;
                    GL11.glScalef(var22, var22, var22);
                    GL11.glRotatef(60.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                    GL11.glRotatef(20.0F, 0.0F, 0.0F, 1.0F);
                }

                int var24 = var20.isLayered() ? 1 : 0;

                for (int var14 = 0; var14 <= var24; var14++) {
                    int var15 = var20.getDisplayColor(var9, var14);
                    float var16 = (var15 >> 16 & 0xFF) / 255.0F;
                    float var17 = (var15 >> 8 & 0xFF) / 255.0F;
                    float var18 = (var15 & 0xFF) / 255.0F;
                    GL11.glColor4f(var16, var17, var18, 1.0F);
                    this.parent.getDispatcher().itemInHandRenderer.render(var1, var9, var14);
                }

                GL11.glPopMatrix();
            }
        }
    }
}

