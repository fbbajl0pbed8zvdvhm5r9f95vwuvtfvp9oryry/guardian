package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BaseArrowEntityRenderer extends EntityRenderer {
    private static final Identifier TEXTURE = new Identifier("textures/entity/arrow.png");

    public BaseArrowEntityRenderer(EntityRenderDispatcher var1) {
        super(var1);
    }

    public void render(AbstractArrowEntity var1, double var2, double var4, double var6, float var8, float var9) {
        this.bindTexture(var1);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        GlStateManager.translate((float)var2, (float)var4, (float)var6);
        GlStateManager.rotate(var1.prevYaw + (var1.yaw - var1.prevYaw) * var9 - 90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(var1.prevPitch + (var1.pitch - var1.prevPitch) * var9, 0.0F, 0.0F, 1.0F);
        Tessellator var10 = Tessellator.getInstance();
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
            GlStateManager.rotate(var23, 0.0F, 0.0F, 1.0F);
        }

        GlStateManager.rotate(45.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.scale(var21, var21, var21);
        GlStateManager.translate(-4.0F, 0.0F, 0.0F);
        GL11.glNormal3f(var21, 0.0F, 0.0F);
        var11.method_21806();
        var11.method_9728(-7.0, -2.0, -2.0, var17, var19);
        var11.method_9728(-7.0, -2.0, 2.0, var18, var19);
        var11.method_9728(-7.0, 2.0, 2.0, var18, var20);
        var11.method_9728(-7.0, 2.0, -2.0, var17, var20);
        var10.method_9927();
        GL11.glNormal3f(-var21, 0.0F, 0.0F);
        var11.method_21806();
        var11.method_9728(-7.0, 2.0, -2.0, var17, var19);
        var11.method_9728(-7.0, 2.0, 2.0, var18, var19);
        var11.method_9728(-7.0, -2.0, 2.0, var18, var20);
        var11.method_9728(-7.0, -2.0, -2.0, var17, var20);
        var10.method_9927();

        for (int var24 = 0; var24 < 4; var24++) {
            GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
            GL11.glNormal3f(0.0F, 0.0F, var21);
            var11.method_21806();
            var11.method_9728(-8.0, -2.0, 0.0, var13, var15);
            var11.method_9728(8.0, -2.0, 0.0, var14, var15);
            var11.method_9728(8.0, 2.0, 0.0, var14, var16);
            var11.method_9728(-8.0, 2.0, 0.0, var13, var16);
            var10.method_9927();
        }

        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTexture(AbstractArrowEntity var1) {
        return TEXTURE;
    }
}

