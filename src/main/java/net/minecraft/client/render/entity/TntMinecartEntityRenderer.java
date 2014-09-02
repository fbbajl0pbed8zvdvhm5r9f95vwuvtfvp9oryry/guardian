package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class TntMinecartEntityRenderer extends MinecartEntityRenderer {
    public TntMinecartEntityRenderer(EntityRenderDispatcher var1) {
        super(var1);
    }

    protected void method_10272(TntMinecartEntity var1, float var2, BlockState var3) {
        int var4 = var1.getFuseTicks();
        if (var4 > -1 && var4 - var2 + 1.0F < 10.0F) {
            float var5 = 1.0F - (var4 - var2 + 1.0F) / 10.0F;
            var5 = MathHelper.clamp(var5, 0.0F, 1.0F);
            var5 *= var5;
            var5 *= var5;
            float var6 = 1.0F + var5 * 0.3F;
            GlStateManager.scale(var6, var6, var6);
        }

        super.method_5180(var1, var2, var3);
        if (var4 > -1 && var4 / 5 % 2 == 0) {
            BlockRenderManager var10 = MinecraftClient.getInstance().getBlockRenderManager();
            GlStateManager.disableTexture();
            GlStateManager.disableLighting();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 772);
            GlStateManager.color(1.0F, 1.0F, 1.0F, (1.0F - (var4 - var2 + 1.0F) / 100.0F) * 0.8F);
            GlStateManager.pushMatrix();
            var10.renderBlockEntity(Blocks.TNT.getDefaultState(), 1.0F);
            GlStateManager.popMatrix();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.disableBlend();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture();
        }
    }
}

