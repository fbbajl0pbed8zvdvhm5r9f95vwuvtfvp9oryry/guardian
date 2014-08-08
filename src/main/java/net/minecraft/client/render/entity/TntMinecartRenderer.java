package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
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

    protected void renderBlockInMinecart(TntMinecartEntity var1, float var2, BlockState var3) {
        int var4 = var1.getFuseTicks();
        if (var4 > -1 && var4 - var2 + 1.0F < 10.0F) {
            float var5 = 1.0F - (var4 - var2 + 1.0F) / 10.0F;
            var5 = MathHelper.clamp(var5, 0.0F, 1.0F);
            var5 *= var5;
            var5 *= var5;
            float var6 = 1.0F + var5 * 0.3F;
            GlStateManager.scalef(var6, var6, var6);
        }

        super.renderBlockInMinecart(var1, var2, var3);
        if (var4 > -1 && var4 / 5 % 2 == 0) {
            BlockRenderDispatcher var10 = Minecraft.getInstance().getBlockRenderDispatcher();
            GlStateManager.disableTexture();
            GlStateManager.disableLighting();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 772);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, (1.0F - (var4 - var2 + 1.0F) / 100.0F) * 0.8F);
            GlStateManager.pushMatrix();
            var10.renderAsItem(Blocks.TNT.defaultState(), 1.0F);
            GlStateManager.popMatrix();
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.disableBlend();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture();
        }
    }
}

