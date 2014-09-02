package net.minecraft.client.render.entity.feature;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2464;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.SnowGolemEntityRenderer;
import net.minecraft.entity.passive.SnowGolemEntity;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class SnowGolemPumpkinFeatureRenderer implements FeatureRenderer {
    private final SnowGolemEntityRenderer snowGolemRenderer;

    public SnowGolemPumpkinFeatureRenderer(SnowGolemEntityRenderer var1) {
        this.snowGolemRenderer = var1;
    }

    public void render(SnowGolemEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        if (!var1.isInvisible()) {
            GlStateManager.pushMatrix();
            this.snowGolemRenderer.getModel().field_1532.preRender(0.0625F);
            float var9 = 0.625F;
            GlStateManager.translate(0.0F, -0.34375F, 0.0F);
            GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.scale(var9, -var9, -var9);
            MinecraftClient.getInstance().getHeldItemRenderer().method_9872(var1, new ItemStack(Blocks.PUMPKIN, 1), class_2464.HEAD);
            GlStateManager.popMatrix();
        }
    }

    @Override
    public boolean combineTextures() {
        return true;
    }
}

