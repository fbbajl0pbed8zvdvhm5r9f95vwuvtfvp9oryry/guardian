package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.projectile.ArrowEntity;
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
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        GL11.glRotatef(var1.lastYaw + (var1.yaw - var1.lastYaw) * var9 - 90.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(var1.lastPitch + (var1.pitch - var1.lastPitch) * var9, 0.0F, 0.0F, 1.0F);
        Tesselator var10 = Tesselator.INSTANCE;
        byte var11 = 0;
        float var12 = 0.0F;
        float var13 = 0.5F;
        float var14 = (0 + var11 * 10) / 32.0F;
        float var15 = (5 + var11 * 10) / 32.0F;
        float var16 = 0.0F;
        float var17 = 0.15625F;
        float var18 = (5 + var11 * 10) / 32.0F;
        float var19 = (10 + var11 * 10) / 32.0F;
        float var20 = 0.05625F;
        GlStateManager.enableRescaleNormal();
        float var21 = var1.shake - var9;
        if (var21 > 0.0F) {
            float var22 = -MathHelper.sin(var21 * 3.0F) * var21;
            GL11.glRotatef(var22, 0.0F, 0.0F, 1.0F);
        }

        GL11.glRotatef(45.0F, 1.0F, 0.0F, 0.0F);
        GL11.glScalef(var20, var20, var20);
        GL11.glTranslatef(-4.0F, 0.0F, 0.0F);
        GL11.glNormal3f(var20, 0.0F, 0.0F);
        var10.begin();
        var10.vertex(-7.0, -2.0, -2.0, var16, var18);
        var10.vertex(-7.0, -2.0, 2.0, var17, var18);
        var10.vertex(-7.0, 2.0, 2.0, var17, var19);
        var10.vertex(-7.0, 2.0, -2.0, var16, var19);
        var10.end();
        GL11.glNormal3f(-var20, 0.0F, 0.0F);
        var10.begin();
        var10.vertex(-7.0, 2.0, -2.0, var16, var18);
        var10.vertex(-7.0, 2.0, 2.0, var17, var18);
        var10.vertex(-7.0, -2.0, 2.0, var17, var19);
        var10.vertex(-7.0, -2.0, -2.0, var16, var19);
        var10.end();

        for (int var23 = 0; var23 < 4; var23++) {
            GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
            GL11.glNormal3f(0.0F, 0.0F, var20);
            var10.begin();
            var10.vertex(-8.0, -2.0, 0.0, var12, var14);
            var10.vertex(8.0, -2.0, 0.0, var13, var14);
            var10.vertex(8.0, 2.0, 0.0, var13, var15);
            var10.vertex(-8.0, 2.0, 0.0, var12, var15);
            var10.end();
        }

        GlStateManager.disableRescaleNormal();
        GL11.glPopMatrix();
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTextureLocation(ArrowEntity var1) {
        return ARROW_LOCATION;
    }
}

