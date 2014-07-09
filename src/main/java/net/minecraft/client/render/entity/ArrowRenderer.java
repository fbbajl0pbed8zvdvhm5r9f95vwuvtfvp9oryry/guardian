package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ArrowRenderer extends EntityRenderer {
    private static final Identifier ARROW_LOCATION = new Identifier("textures/entity/arrow.png");

    public ArrowRenderer(EntityRenderDispatcher var1) {
        super(var1);
    }

    public void render(ArrowEntity var1, double var2, double var4, double var6, float var8, float var9) {
        this.bindTexture(var1);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        GlStateManager.translatef((float)var2, (float)var4, (float)var6);
        GlStateManager.rotatef(var1.lastYaw + (var1.yaw - var1.lastYaw) * var9 - 90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(var1.lastPitch + (var1.pitch - var1.lastPitch) * var9, 0.0F, 0.0F, 1.0F);
        Tesselator var10 = Tesselator.getInstance();
        BufferBuilder var11 = var10.getBuffer();
        byte var12 = 0;
        float var13 = 0.0F;
        float var14 = 0.5F;
        float var15 = (0 + var12 * 10) / 32.0F;
        float var16 = (5 + var12 * 10) / 32.0F;
        float var17 = 0.0F;
        float var18 = 0.15625F;
        float var19 = (5 + var12 * 10) / 32.0F;
        float var20 = (10 + var12 * 10) / 32.0F;
        float var21 = 0.05625F;
        GlStateManager.enableRescaleNormal();
        float var22 = var1.shake - var9;
        if (var22 > 0.0F) {
            float var23 = -MathHelper.sin(var22 * 3.0F) * var22;
            GlStateManager.rotatef(var23, 0.0F, 0.0F, 1.0F);
        }

        GlStateManager.rotatef(45.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.scalef(var21, var21, var21);
        GlStateManager.translatef(-4.0F, 0.0F, 0.0F);
        GL11.glNormal3f(var21, 0.0F, 0.0F);
        var11.begin();
        var11.vertex(-7.0, -2.0, -2.0, var17, var19);
        var11.vertex(-7.0, -2.0, 2.0, var18, var19);
        var11.vertex(-7.0, 2.0, 2.0, var18, var20);
        var11.vertex(-7.0, 2.0, -2.0, var17, var20);
        var10.end();
        GL11.glNormal3f(-var21, 0.0F, 0.0F);
        var11.begin();
        var11.vertex(-7.0, 2.0, -2.0, var17, var19);
        var11.vertex(-7.0, 2.0, 2.0, var18, var19);
        var11.vertex(-7.0, -2.0, 2.0, var18, var20);
        var11.vertex(-7.0, -2.0, -2.0, var17, var20);
        var10.end();

        for (int var24 = 0; var24 < 4; var24++) {
            GlStateManager.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
            GL11.glNormal3f(0.0F, 0.0F, var21);
            var11.begin();
            var11.vertex(-8.0, -2.0, 0.0, var13, var15);
            var11.vertex(8.0, -2.0, 0.0, var14, var15);
            var11.vertex(8.0, 2.0, 0.0, var14, var16);
            var11.vertex(-8.0, 2.0, 0.0, var13, var16);
            var10.end();
        }

        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTextureLocation(ArrowEntity var1) {
        return ARROW_LOCATION;
    }
}

