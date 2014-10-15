package net.minecraft.client.render.entity.feature;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2464;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.WitchEntityRenderer;
import net.minecraft.client.render.entity.model.WitchEntityModel;
import net.minecraft.entity.mob.WitchEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

@Environment(EnvType.CLIENT)
public class WitchHeldItemFeatureRenderer implements FeatureRenderer {
    private final WitchEntityRenderer witchRenderer;

    public WitchHeldItemFeatureRenderer(WitchEntityRenderer var1) {
        this.witchRenderer = var1;
    }

    public void render(WitchEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        ItemStack var9 = var1.getStackInHand();
        if (var9 != null) {
            GlStateManager.color(1.0F, 1.0F, 1.0F);
            GlStateManager.pushMatrix();
            if (this.witchRenderer.getModel().child) {
                GlStateManager.translate(0.0F, 0.625F, 0.0F);
                GlStateManager.rotate(-20.0F, -1.0F, 0.0F, 0.0F);
                float var10 = 0.5F;
                GlStateManager.scale(var10, var10, var10);
            }

            ((WitchEntityModel)this.witchRenderer.getModel()).field_5132.preRender(0.0625F);
            GlStateManager.translate(-0.0625F, 0.53125F, 0.21875F);
            Item var13 = var9.getItem();
            MinecraftClient var11 = MinecraftClient.getInstance();
            if (var13 instanceof BlockItem && var11.getBlockRenderManager().method_9948(Block.getBlockFromItem(var13), var9.getData())) {
                GlStateManager.translate(0.0F, 0.0625F, -0.25F);
                GlStateManager.rotate(30.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotate(-5.0F, 0.0F, 1.0F, 0.0F);
                float var16 = 0.375F;
                GlStateManager.scale(var16, -var16, var16);
            } else if (var13 == Items.BOW) {
                GlStateManager.translate(0.0F, 0.125F, -0.125F);
                GlStateManager.rotate(-45.0F, 0.0F, 1.0F, 0.0F);
                float var12 = 0.625F;
                GlStateManager.scale(var12, -var12, var12);
                GlStateManager.rotate(-100.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotate(-20.0F, 0.0F, 1.0F, 0.0F);
            } else if (var13.isHandheld()) {
                if (var13.shouldRotate()) {
                    GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
                    GlStateManager.translate(0.0F, -0.0625F, 0.0F);
                }

                this.witchRenderer.translate();
                GlStateManager.translate(0.0625F, -0.125F, 0.0F);
                float var14 = 0.625F;
                GlStateManager.scale(var14, -var14, var14);
                GlStateManager.rotate(0.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotate(0.0F, 0.0F, 1.0F, 0.0F);
            } else {
                GlStateManager.translate(0.1875F, 0.1875F, 0.0F);
                float var15 = 0.875F;
                GlStateManager.scale(var15, var15, var15);
                GlStateManager.rotate(-20.0F, 0.0F, 0.0F, 1.0F);
                GlStateManager.rotate(-60.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotate(-30.0F, 0.0F, 0.0F, 1.0F);
            }

            GlStateManager.rotate(-15.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(40.0F, 0.0F, 0.0F, 1.0F);
            var11.getHeldItemRenderer().method_9872(var1, var9, class_2464.THIRD_PERSON);
            GlStateManager.popMatrix();
        }
    }

    @Override
    public boolean combineTextures() {
        return false;
    }
}

