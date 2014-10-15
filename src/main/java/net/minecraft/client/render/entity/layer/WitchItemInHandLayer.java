package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.WitchRenderer;
import net.minecraft.client.render.model.block.ModelTransformations__Type;
import net.minecraft.client.render.model.entity.WitchModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.monster.WitchEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

@Environment(EnvType.CLIENT)
public class WitchItemInHandLayer implements EntityRenderLayer {
    private final WitchRenderer parent;

    public WitchItemInHandLayer(WitchRenderer var1) {
        this.parent = var1;
    }

    public void render(WitchEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        ItemStack var9 = var1.getDisplayItemInHand();
        if (var9 != null) {
            GlStateManager.color3f(1.0F, 1.0F, 1.0F);
            GlStateManager.pushMatrix();
            if (this.parent.getModel().isBaby) {
                GlStateManager.translatef(0.0F, 0.625F, 0.0F);
                GlStateManager.rotatef(-20.0F, -1.0F, 0.0F, 0.0F);
                float var10 = 0.5F;
                GlStateManager.scalef(var10, var10, var10);
            }

            ((WitchModel)this.parent.getModel()).nose.transform(0.0625F);
            GlStateManager.translatef(-0.0625F, 0.53125F, 0.21875F);
            Item var13 = var9.getItem();
            Minecraft var11 = Minecraft.getInstance();
            if (var13 instanceof BlockItem && var11.getBlockRenderDispatcher().isItem3d(Block.byItem(var13), var9.getMetadata())) {
                GlStateManager.translatef(0.0F, 0.0625F, -0.25F);
                GlStateManager.rotatef(30.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotatef(-5.0F, 0.0F, 1.0F, 0.0F);
                float var16 = 0.375F;
                GlStateManager.scalef(var16, -var16, var16);
            } else if (var13 == Items.BOW) {
                GlStateManager.translatef(0.0F, 0.125F, -0.125F);
                GlStateManager.rotatef(-45.0F, 0.0F, 1.0F, 0.0F);
                float var12 = 0.625F;
                GlStateManager.scalef(var12, -var12, var12);
                GlStateManager.rotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotatef(-20.0F, 0.0F, 1.0F, 0.0F);
            } else if (var13.isHandheld()) {
                if (var13.shouldRotate()) {
                    GlStateManager.rotatef(180.0F, 0.0F, 0.0F, 1.0F);
                    GlStateManager.translatef(0.0F, -0.0625F, 0.0F);
                }

                this.parent.glTranslate();
                GlStateManager.translatef(0.0625F, -0.125F, 0.0F);
                float var14 = 0.625F;
                GlStateManager.scalef(var14, -var14, var14);
                GlStateManager.rotatef(0.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotatef(0.0F, 0.0F, 1.0F, 0.0F);
            } else {
                GlStateManager.translatef(0.1875F, 0.1875F, 0.0F);
                float var15 = 0.875F;
                GlStateManager.scalef(var15, var15, var15);
                GlStateManager.rotatef(-20.0F, 0.0F, 0.0F, 1.0F);
                GlStateManager.rotatef(-60.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotatef(-30.0F, 0.0F, 0.0F, 1.0F);
            }

            GlStateManager.rotatef(-15.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotatef(40.0F, 0.0F, 0.0F, 1.0F);
            var11.getItemInHandRenderer().render(var1, var9, ModelTransformations__Type.THIRD_PERSON);
            GlStateManager.popMatrix();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

