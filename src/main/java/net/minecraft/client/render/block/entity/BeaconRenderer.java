package net.minecraft.client.render.block.entity;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BeaconBlockEntity__BeamSection;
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
            List var13 = var1.getBeamSections();
            int var14 = 0;

            for (int var15 = 0; var15 < var13.size(); var15++) {
                BeaconBlockEntity__BeamSection var16 = (BeaconBlockEntity__BeamSection)var13.get(var15);
                int var17 = var14 + var16.getHeight();
                this.bindTexture(BEACON_BEAM_LOCATION);
                GL11.glTexParameterf(3553, 10242, 10497.0F);
                GL11.glTexParameterf(3553, 10243, 10497.0F);
                GlStateManager.disableLighting();
                GlStateManager.disableCull();
                GlStateManager.disableBlend();
                GlStateManager.depthMask(true);
                GlStateManager.blendFuncSeparate(770, 1, 1, 0);
                double var18 = (double)var1.getWorld().getTime() + var8;
                double var20 = MathHelper.floorDiff(-var18 * 0.2 - MathHelper.floor(-var18 * 0.1));
                double var22 = var18 * 0.025 * -1.5;
                var12.begin();
                double var24 = 0.2;
                double var26 = 0.5 + Math.cos(var22 + (Math.PI * 3.0 / 4.0)) * var24;
                double var28 = 0.5 + Math.sin(var22 + (Math.PI * 3.0 / 4.0)) * var24;
                double var30 = 0.5 + Math.cos(var22 + (Math.PI / 4)) * var24;
                double var32 = 0.5 + Math.sin(var22 + (Math.PI / 4)) * var24;
                double var34 = 0.5 + Math.cos(var22 + (Math.PI * 5.0 / 4.0)) * var24;
                double var36 = 0.5 + Math.sin(var22 + (Math.PI * 5.0 / 4.0)) * var24;
                double var38 = 0.5 + Math.cos(var22 + (Math.PI * 7.0 / 4.0)) * var24;
                double var40 = 0.5 + Math.sin(var22 + (Math.PI * 7.0 / 4.0)) * var24;
                double var42 = 0.0;
                double var44 = 1.0;
                double var46 = -1.0 + var20;
                double var48 = var16.getHeight() * var10 * (0.5 / var24) + var46;
                var12.color(var16.getColor()[0], var16.getColor()[1], var16.getColor()[2], 0.125F);
                var12.vertex(var2 + var26, var4 + var17, var6 + var28, var44, var48);
                var12.vertex(var2 + var26, var4 + var14, var6 + var28, var44, var46);
                var12.vertex(var2 + var30, var4 + var14, var6 + var32, var42, var46);
                var12.vertex(var2 + var30, var4 + var17, var6 + var32, var42, var48);
                var12.vertex(var2 + var38, var4 + var17, var6 + var40, var44, var48);
                var12.vertex(var2 + var38, var4 + var14, var6 + var40, var44, var46);
                var12.vertex(var2 + var34, var4 + var14, var6 + var36, var42, var46);
                var12.vertex(var2 + var34, var4 + var17, var6 + var36, var42, var48);
                var12.vertex(var2 + var30, var4 + var17, var6 + var32, var44, var48);
                var12.vertex(var2 + var30, var4 + var14, var6 + var32, var44, var46);
                var12.vertex(var2 + var38, var4 + var14, var6 + var40, var42, var46);
                var12.vertex(var2 + var38, var4 + var17, var6 + var40, var42, var48);
                var12.vertex(var2 + var34, var4 + var17, var6 + var36, var44, var48);
                var12.vertex(var2 + var34, var4 + var14, var6 + var36, var44, var46);
                var12.vertex(var2 + var26, var4 + var14, var6 + var28, var42, var46);
                var12.vertex(var2 + var26, var4 + var17, var6 + var28, var42, var48);
                var11.end();
                GlStateManager.enableBlend();
                GlStateManager.blendFuncSeparate(770, 771, 1, 0);
                GlStateManager.depthMask(false);
                var12.begin();
                var12.color(var16.getColor()[0], var16.getColor()[1], var16.getColor()[2], 0.125F);
                var22 = 0.2;
                var24 = 0.2;
                var26 = 0.8;
                var28 = 0.2;
                var30 = 0.2;
                var32 = 0.8;
                var34 = 0.8;
                var36 = 0.8;
                var38 = 0.0;
                var40 = 1.0;
                var42 = -1.0 + var20;
                var44 = var16.getHeight() * var10 + var42;
                var12.vertex(var2 + var22, var4 + var17, var6 + var24, var40, var44);
                var12.vertex(var2 + var22, var4 + var14, var6 + var24, var40, var42);
                var12.vertex(var2 + var26, var4 + var14, var6 + var28, var38, var42);
                var12.vertex(var2 + var26, var4 + var17, var6 + var28, var38, var44);
                var12.vertex(var2 + var34, var4 + var17, var6 + var36, var40, var44);
                var12.vertex(var2 + var34, var4 + var14, var6 + var36, var40, var42);
                var12.vertex(var2 + var30, var4 + var14, var6 + var32, var38, var42);
                var12.vertex(var2 + var30, var4 + var17, var6 + var32, var38, var44);
                var12.vertex(var2 + var26, var4 + var17, var6 + var28, var40, var44);
                var12.vertex(var2 + var26, var4 + var14, var6 + var28, var40, var42);
                var12.vertex(var2 + var34, var4 + var14, var6 + var36, var38, var42);
                var12.vertex(var2 + var34, var4 + var17, var6 + var36, var38, var44);
                var12.vertex(var2 + var30, var4 + var17, var6 + var32, var40, var44);
                var12.vertex(var2 + var30, var4 + var14, var6 + var32, var40, var42);
                var12.vertex(var2 + var22, var4 + var14, var6 + var24, var38, var42);
                var12.vertex(var2 + var22, var4 + var17, var6 + var24, var38, var44);
                var11.end();
                GlStateManager.enableLighting();
                GlStateManager.enableTexture();
                GlStateManager.depthMask(true);
                var14 = var17;
            }
        }
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }
}

