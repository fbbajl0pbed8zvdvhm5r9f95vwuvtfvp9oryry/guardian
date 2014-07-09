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

    public void render(BeaconBlockEntity var1, double var2, double var4, double var6, float var8) {
        float var9 = var1.getBeamAngle();
        GlStateManager.alphaFunc(516, 0.1F);
        if (var9 > 0.0F) {
            Tesselator var10 = Tesselator.getInstance();
            BufferBuilder var11 = var10.getBuffer();
            this.bindTexture(BEACON_BEAM_LOCATION);
            GL11.glTexParameterf(3553, 10242, 10497.0F);
            GL11.glTexParameterf(3553, 10243, 10497.0F);
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            GlStateManager.disableBlend();
            GlStateManager.depthMask(true);
            GlStateManager.blendFuncSeparate(770, 1, 1, 0);
            float var12 = (float)var1.getWorld().getTime() + var8;
            float var13 = -var12 * 0.2F - MathHelper.floor(-var12 * 0.1F);
            byte var14 = 1;
            double var15 = var12 * 0.025 * (1.0 - (var14 & 1) * 2.5);
            var11.begin();
            var11.color(255, 255, 255, 32);
            double var17 = var14 * 0.2;
            double var19 = 0.5 + Math.cos(var15 + (Math.PI * 3.0 / 4.0)) * var17;
            double var21 = 0.5 + Math.sin(var15 + (Math.PI * 3.0 / 4.0)) * var17;
            double var23 = 0.5 + Math.cos(var15 + (Math.PI / 4)) * var17;
            double var25 = 0.5 + Math.sin(var15 + (Math.PI / 4)) * var17;
            double var27 = 0.5 + Math.cos(var15 + (Math.PI * 5.0 / 4.0)) * var17;
            double var29 = 0.5 + Math.sin(var15 + (Math.PI * 5.0 / 4.0)) * var17;
            double var31 = 0.5 + Math.cos(var15 + (Math.PI * 7.0 / 4.0)) * var17;
            double var33 = 0.5 + Math.sin(var15 + (Math.PI * 7.0 / 4.0)) * var17;
            double var35 = 256.0F * var9;
            double var37 = 0.0;
            double var39 = 1.0;
            double var41 = -1.0F + var13;
            double var43 = 256.0F * var9 * (0.5 / var17) + var41;
            var11.vertex(var2 + var19, var4 + var35, var6 + var21, var39, var43);
            var11.vertex(var2 + var19, var4, var6 + var21, var39, var41);
            var11.vertex(var2 + var23, var4, var6 + var25, var37, var41);
            var11.vertex(var2 + var23, var4 + var35, var6 + var25, var37, var43);
            var11.vertex(var2 + var31, var4 + var35, var6 + var33, var39, var43);
            var11.vertex(var2 + var31, var4, var6 + var33, var39, var41);
            var11.vertex(var2 + var27, var4, var6 + var29, var37, var41);
            var11.vertex(var2 + var27, var4 + var35, var6 + var29, var37, var43);
            var11.vertex(var2 + var23, var4 + var35, var6 + var25, var39, var43);
            var11.vertex(var2 + var23, var4, var6 + var25, var39, var41);
            var11.vertex(var2 + var31, var4, var6 + var33, var37, var41);
            var11.vertex(var2 + var31, var4 + var35, var6 + var33, var37, var43);
            var11.vertex(var2 + var27, var4 + var35, var6 + var29, var39, var43);
            var11.vertex(var2 + var27, var4, var6 + var29, var39, var41);
            var11.vertex(var2 + var19, var4, var6 + var21, var37, var41);
            var11.vertex(var2 + var19, var4 + var35, var6 + var21, var37, var43);
            var10.end();
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            GlStateManager.depthMask(false);
            var11.begin();
            var11.color(255, 255, 255, 32);
            double var45 = 0.2;
            double var16 = 0.2;
            double var18 = 0.8;
            double var20 = 0.2;
            double var22 = 0.2;
            double var24 = 0.8;
            double var26 = 0.8;
            double var28 = 0.8;
            double var30 = 256.0F * var9;
            double var32 = 0.0;
            double var34 = 1.0;
            double var36 = -1.0F + var13;
            double var38 = 256.0F * var9 + var36;
            var11.vertex(var2 + var45, var4 + var30, var6 + var16, var34, var38);
            var11.vertex(var2 + var45, var4, var6 + var16, var34, var36);
            var11.vertex(var2 + var18, var4, var6 + var20, var32, var36);
            var11.vertex(var2 + var18, var4 + var30, var6 + var20, var32, var38);
            var11.vertex(var2 + var26, var4 + var30, var6 + var28, var34, var38);
            var11.vertex(var2 + var26, var4, var6 + var28, var34, var36);
            var11.vertex(var2 + var22, var4, var6 + var24, var32, var36);
            var11.vertex(var2 + var22, var4 + var30, var6 + var24, var32, var38);
            var11.vertex(var2 + var18, var4 + var30, var6 + var20, var34, var38);
            var11.vertex(var2 + var18, var4, var6 + var20, var34, var36);
            var11.vertex(var2 + var26, var4, var6 + var28, var32, var36);
            var11.vertex(var2 + var26, var4 + var30, var6 + var28, var32, var38);
            var11.vertex(var2 + var22, var4 + var30, var6 + var24, var34, var38);
            var11.vertex(var2 + var22, var4, var6 + var24, var34, var36);
            var11.vertex(var2 + var45, var4, var6 + var16, var32, var36);
            var11.vertex(var2 + var45, var4 + var30, var6 + var16, var32, var38);
            var10.end();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture();
            GlStateManager.depthMask(true);
        }
    }
}

