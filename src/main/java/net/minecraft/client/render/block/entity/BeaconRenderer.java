package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BeaconRenderer extends BlockEntityRenderer {
    private static final Identifier BEACON_BEAM_LOCATION = new Identifier("textures/entity/beacon_beam.png");

    public void render(BeaconBlockEntity var1, double var2, double var4, double var6, float var8, int var9) {
        float var10 = var1.getBeamAngle();
        GlStateManager.alphaFunc(516, 0.1F);
        if (var10 > 0.0F) {
            Tesselator var11 = Tesselator.getInstance();
            BufferBuilder var12 = var11.getBuffer();
            this.bindTexture(BEACON_BEAM_LOCATION);
            GL11.glTexParameterf(3553, 10242, 10497.0F);
            GL11.glTexParameterf(3553, 10243, 10497.0F);
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            GlStateManager.disableBlend();
            GlStateManager.depthMask(true);
            GlStateManager.blendFuncSeparate(770, 1, 1, 0);
            float var13 = (float)var1.getWorld().getTime() + var8;
            float var14 = -var13 * 0.2F - MathHelper.floor(-var13 * 0.1F);
            byte var15 = 1;
            double var16 = var13 * 0.025 * (1.0 - (var15 & 1) * 2.5);
            var12.begin();
            var12.color(255, 255, 255, 32);
            double var18 = var15 * 0.2;
            double var20 = 0.5 + Math.cos(var16 + (Math.PI * 3.0 / 4.0)) * var18;
            double var22 = 0.5 + Math.sin(var16 + (Math.PI * 3.0 / 4.0)) * var18;
            double var24 = 0.5 + Math.cos(var16 + (Math.PI / 4)) * var18;
            double var26 = 0.5 + Math.sin(var16 + (Math.PI / 4)) * var18;
            double var28 = 0.5 + Math.cos(var16 + (Math.PI * 5.0 / 4.0)) * var18;
            double var30 = 0.5 + Math.sin(var16 + (Math.PI * 5.0 / 4.0)) * var18;
            double var32 = 0.5 + Math.cos(var16 + (Math.PI * 7.0 / 4.0)) * var18;
            double var34 = 0.5 + Math.sin(var16 + (Math.PI * 7.0 / 4.0)) * var18;
            double var36 = 256.0F * var10;
            double var38 = 0.0;
            double var40 = 1.0;
            double var42 = -1.0F + var14;
            double var44 = 256.0F * var10 * (0.5 / var18) + var42;
            var12.vertex(var2 + var20, var4 + var36, var6 + var22, var40, var44);
            var12.vertex(var2 + var20, var4, var6 + var22, var40, var42);
            var12.vertex(var2 + var24, var4, var6 + var26, var38, var42);
            var12.vertex(var2 + var24, var4 + var36, var6 + var26, var38, var44);
            var12.vertex(var2 + var32, var4 + var36, var6 + var34, var40, var44);
            var12.vertex(var2 + var32, var4, var6 + var34, var40, var42);
            var12.vertex(var2 + var28, var4, var6 + var30, var38, var42);
            var12.vertex(var2 + var28, var4 + var36, var6 + var30, var38, var44);
            var12.vertex(var2 + var24, var4 + var36, var6 + var26, var40, var44);
            var12.vertex(var2 + var24, var4, var6 + var26, var40, var42);
            var12.vertex(var2 + var32, var4, var6 + var34, var38, var42);
            var12.vertex(var2 + var32, var4 + var36, var6 + var34, var38, var44);
            var12.vertex(var2 + var28, var4 + var36, var6 + var30, var40, var44);
            var12.vertex(var2 + var28, var4, var6 + var30, var40, var42);
            var12.vertex(var2 + var20, var4, var6 + var22, var38, var42);
            var12.vertex(var2 + var20, var4 + var36, var6 + var22, var38, var44);
            var11.end();
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            GlStateManager.depthMask(false);
            var12.begin();
            var12.color(255, 255, 255, 32);
            double var46 = 0.2;
            double var17 = 0.2;
            double var19 = 0.8;
            double var21 = 0.2;
            double var23 = 0.2;
            double var25 = 0.8;
            double var27 = 0.8;
            double var29 = 0.8;
            double var31 = 256.0F * var10;
            double var33 = 0.0;
            double var35 = 1.0;
            double var37 = -1.0F + var14;
            double var39 = 256.0F * var10 + var37;
            var12.vertex(var2 + var46, var4 + var31, var6 + var17, var35, var39);
            var12.vertex(var2 + var46, var4, var6 + var17, var35, var37);
            var12.vertex(var2 + var19, var4, var6 + var21, var33, var37);
            var12.vertex(var2 + var19, var4 + var31, var6 + var21, var33, var39);
            var12.vertex(var2 + var27, var4 + var31, var6 + var29, var35, var39);
            var12.vertex(var2 + var27, var4, var6 + var29, var35, var37);
            var12.vertex(var2 + var23, var4, var6 + var25, var33, var37);
            var12.vertex(var2 + var23, var4 + var31, var6 + var25, var33, var39);
            var12.vertex(var2 + var19, var4 + var31, var6 + var21, var35, var39);
            var12.vertex(var2 + var19, var4, var6 + var21, var35, var37);
            var12.vertex(var2 + var27, var4, var6 + var29, var33, var37);
            var12.vertex(var2 + var27, var4 + var31, var6 + var29, var33, var39);
            var12.vertex(var2 + var23, var4 + var31, var6 + var25, var35, var39);
            var12.vertex(var2 + var23, var4, var6 + var25, var35, var37);
            var12.vertex(var2 + var46, var4, var6 + var17, var33, var37);
            var12.vertex(var2 + var46, var4 + var31, var6 + var17, var33, var39);
            var11.end();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture();
            GlStateManager.depthMask(true);
        }
    }
}

