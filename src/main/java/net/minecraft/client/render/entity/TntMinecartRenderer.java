package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class TntMinecartRenderer extends MinecartRenderer {
    public TntMinecartRenderer(EntityRenderDispatcher var1) {
        super(var1);
    }

    protected void renderBlockInMinecart(TntMinecartEntity var1, float var2, Block var3, int var4) {
        int var5 = var1.getFuseTicks();
        if (var5 > -1 && var5 - var2 + 1.0F < 10.0F) {
            float var6 = 1.0F - (var5 - var2 + 1.0F) / 10.0F;
            var6 = MathHelper.clamp(var6, 0.0F, 1.0F);
            var6 *= var6;
            var6 *= var6;
            float var7 = 1.0F + var6 * 0.3F;
            GlStateManager.scalef(var7, var7, var7);
        }

        super.renderBlockInMinecart(var1, var2, var3, var4);
        if (var5 > -1 && var5 / 5 % 2 == 0) {
            BlockRenderDispatcher var11 = Minecraft.getInstance().getBlockRenderDispatcher();
            GlStateManager.disableTexture();
            GlStateManager.disableLighting();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 772);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, (1.0F - (var5 - var2 + 1.0F) / 100.0F) * 0.8F);
            GlStateManager.pushMatrix();
            var11.renderAsItem(Blocks.TNT, 0, 1.0F);
            GlStateManager.popMatrix();
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.disableBlend();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture();
        }
    }
}

