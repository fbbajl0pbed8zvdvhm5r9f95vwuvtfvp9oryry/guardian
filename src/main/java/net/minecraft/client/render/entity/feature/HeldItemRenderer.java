package net.minecraft.client.render.entity.feature;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2464;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.BiPedModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

@Environment(EnvType.CLIENT)
public class HeldItemRenderer implements FeatureRenderer {
    private final LivingEntityRenderer entityRenderer;

    public HeldItemRenderer(LivingEntityRenderer var1) {
        this.entityRenderer = var1;
    }

    @Override
    public void render(LivingEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        ItemStack var9 = var1.getStackInHand();
        if (var9 != null) {
            GlStateManager.pushMatrix();
            if (this.entityRenderer.getModel().child) {
                float var10 = 0.5F;
                GlStateManager.translate(0.0F, 0.625F, 0.0F);
                GlStateManager.rotate(-20.0F, -1.0F, 0.0F, 0.0F);
                GlStateManager.scale(var10, var10, var10);
            }

            ((BiPedModel)this.entityRenderer.getModel()).setArmAngle(0.0625F);
            GlStateManager.translate(-0.0625F, 0.4375F, 0.0625F);
            if (var1 instanceof PlayerEntity && ((PlayerEntity)var1).fishHook != null) {
                var9 = new ItemStack(Items.FISHING_ROD, 0);
            }

            Item var13 = var9.getItem();
            MinecraftClient var11 = MinecraftClient.getInstance();
            if (var13 instanceof BlockItem && Block.getBlockFromItem(var13).getBlockType() == 2) {
                GlStateManager.translate(0.0F, 0.1875F, -0.3125F);
                GlStateManager.rotate(20.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotate(45.0F, 0.0F, 1.0F, 0.0F);
                float var12 = 0.375F;
                GlStateManager.scale(-var12, -var12, var12);
            }

            if (var1.isSneaking()) {
                GlStateManager.translate(0.0F, 0.203125F, 0.0F);
            }

            var11.getHeldItemRenderer().method_9872(var1, var9, class_2464.THIRD_PERSON);
            GlStateManager.popMatrix();
        }
    }

    @Override
    public boolean combineTextures() {
        return false;
    }
}

