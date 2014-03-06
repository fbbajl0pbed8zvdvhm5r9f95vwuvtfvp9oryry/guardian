package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class TntMinecartRenderer extends MinecartRenderer {
    public TntMinecartRenderer(EntityRenderDispatcher var1) {
        super(var1);
    }

    protected void renderBlockInMinecart(TntMinecartEntity var1, float var2, Block var3, int var4) {
        int var5 = var1.getFuseTicks();
        if (var5 > -1 && var5 - var2 + 1.0F < 10.0F) {
            float var6 = 1.0F - (var5 - var2 + 1.0F) / 10.0F;
            if (var6 < 0.0F) {
                var6 = 0.0F;
            }

            if (var6 > 1.0F) {
                var6 = 1.0F;
            }

            var6 *= var6;
            var6 *= var6;
            float var7 = 1.0F + var6 * 0.3F;
            GL11.glScalef(var7, var7, var7);
        }

        super.renderBlockInMinecart(var1, var2, var3, var4);
        if (var5 > -1 && var5 / 5 % 2 == 0) {
            BlockRenderDispatcher var10 = Minecraft.getInstance().getBlockRenderDispatcher();
            GL11.glDisable(3553);
            GL11.glDisable(2896);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 772);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, (1.0F - (var5 - var2 + 1.0F) / 100.0F) * 0.8F);
            GL11.glPushMatrix();
            var10.renderAsItem(Blocks.TNT, 0, 1.0F);
            GL11.glPopMatrix();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glDisable(3042);
            GL11.glEnable(2896);
            GL11.glEnable(3553);
        }
    }
}

