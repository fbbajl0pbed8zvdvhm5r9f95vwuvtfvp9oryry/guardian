package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BeaconRenderer extends BlockEntityRenderer {
    private static final Identifier BEACON_BEAM_LOCATION = new Identifier("textures/entity/beacon_beam.png");

    public void render(BeaconBlockEntity var1, double var2, double var4, double var6, float var8) {
        float var9 = var1.getBeamAngle();
        GlStateManager.alphaFunc(516, 0.1F);
        if (var9 > 0.0F) {
            Tesselator var10 = Tesselator.INSTANCE;
            this.bindTexture(BEACON_BEAM_LOCATION);
            GL11.glTexParameterf(3553, 10242, 10497.0F);
            GL11.glTexParameterf(3553, 10243, 10497.0F);
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            GlStateManager.disableBlend();
            GlStateManager.depthMask(true);
            GlStateManager.blendFuncSeparate(770, 1, 1, 0);
            float var11 = (float)var1.getWorld().getTime() + var8;
            float var12 = -var11 * 0.2F - MathHelper.floor(-var11 * 0.1F);
            byte var13 = 1;
            double var14 = var11 * 0.025 * (1.0 - (var13 & 1) * 2.5);
            var10.begin();
            var10.color(255, 255, 255, 32);
            double var16 = var13 * 0.2;
            double var18 = 0.5 + Math.cos(var14 + (Math.PI * 3.0 / 4.0)) * var16;
            double var20 = 0.5 + Math.sin(var14 + (Math.PI * 3.0 / 4.0)) * var16;
            double var22 = 0.5 + Math.cos(var14 + (Math.PI / 4)) * var16;
            double var24 = 0.5 + Math.sin(var14 + (Math.PI / 4)) * var16;
            double var26 = 0.5 + Math.cos(var14 + (Math.PI * 5.0 / 4.0)) * var16;
            double var28 = 0.5 + Math.sin(var14 + (Math.PI * 5.0 / 4.0)) * var16;
            double var30 = 0.5 + Math.cos(var14 + (Math.PI * 7.0 / 4.0)) * var16;
            double var32 = 0.5 + Math.sin(var14 + (Math.PI * 7.0 / 4.0)) * var16;
            double var34 = 256.0F * var9;
            double var36 = 0.0;
            double var38 = 1.0;
            double var40 = -1.0F + var12;
            double var42 = 256.0F * var9 * (0.5 / var16) + var40;
            var10.vertex(var2 + var18, var4 + var34, var6 + var20, var38, var42);
            var10.vertex(var2 + var18, var4, var6 + var20, var38, var40);
            var10.vertex(var2 + var22, var4, var6 + var24, var36, var40);
            var10.vertex(var2 + var22, var4 + var34, var6 + var24, var36, var42);
            var10.vertex(var2 + var30, var4 + var34, var6 + var32, var38, var42);
            var10.vertex(var2 + var30, var4, var6 + var32, var38, var40);
            var10.vertex(var2 + var26, var4, var6 + var28, var36, var40);
            var10.vertex(var2 + var26, var4 + var34, var6 + var28, var36, var42);
            var10.vertex(var2 + var22, var4 + var34, var6 + var24, var38, var42);
            var10.vertex(var2 + var22, var4, var6 + var24, var38, var40);
            var10.vertex(var2 + var30, var4, var6 + var32, var36, var40);
            var10.vertex(var2 + var30, var4 + var34, var6 + var32, var36, var42);
            var10.vertex(var2 + var26, var4 + var34, var6 + var28, var38, var42);
            var10.vertex(var2 + var26, var4, var6 + var28, var38, var40);
            var10.vertex(var2 + var18, var4, var6 + var20, var36, var40);
            var10.vertex(var2 + var18, var4 + var34, var6 + var20, var36, var42);
            var10.end();
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            GlStateManager.depthMask(false);
            var10.begin();
            var10.color(255, 255, 255, 32);
            double var44 = 0.2;
            double var15 = 0.2;
            double var17 = 0.8;
            double var19 = 0.2;
            double var21 = 0.2;
            double var23 = 0.8;
            double var25 = 0.8;
            double var27 = 0.8;
            double var29 = 256.0F * var9;
            double var31 = 0.0;
            double var33 = 1.0;
            double var35 = -1.0F + var12;
            double var37 = 256.0F * var9 + var35;
            var10.vertex(var2 + var44, var4 + var29, var6 + var15, var33, var37);
            var10.vertex(var2 + var44, var4, var6 + var15, var33, var35);
            var10.vertex(var2 + var17, var4, var6 + var19, var31, var35);
            var10.vertex(var2 + var17, var4 + var29, var6 + var19, var31, var37);
            var10.vertex(var2 + var25, var4 + var29, var6 + var27, var33, var37);
            var10.vertex(var2 + var25, var4, var6 + var27, var33, var35);
            var10.vertex(var2 + var21, var4, var6 + var23, var31, var35);
            var10.vertex(var2 + var21, var4 + var29, var6 + var23, var31, var37);
            var10.vertex(var2 + var17, var4 + var29, var6 + var19, var33, var37);
            var10.vertex(var2 + var17, var4, var6 + var19, var33, var35);
            var10.vertex(var2 + var25, var4, var6 + var27, var31, var35);
            var10.vertex(var2 + var25, var4 + var29, var6 + var27, var31, var37);
            var10.vertex(var2 + var21, var4 + var29, var6 + var23, var33, var37);
            var10.vertex(var2 + var21, var4, var6 + var23, var33, var35);
            var10.vertex(var2 + var44, var4, var6 + var15, var31, var35);
            var10.vertex(var2 + var44, var4 + var29, var6 + var15, var31, var37);
            var10.end();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture();
            GlStateManager.depthMask(true);
        }
    }
}

