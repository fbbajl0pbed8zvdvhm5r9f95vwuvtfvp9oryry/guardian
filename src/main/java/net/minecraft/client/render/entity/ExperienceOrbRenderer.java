package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.BlockRenderer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ExperienceOrbRenderer extends EntityRenderer {
    private BlockRenderer blockRenderer = new BlockRenderer();
    public boolean fullBright = true;

    public ExperienceOrbRenderer() {
        this.shadowSize = 0.15F;
        this.shadowDarkness = 0.75F;
    }

    public void render(ExperienceOrbEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        int var10 = var1.getSize();
        this.bindTexture("/item/xporb.png");
        Tesselator var11 = Tesselator.INSTANCE;
        float var12 = (var10 % 4 * 16 + 0) / 64.0F;
        float var13 = (var10 % 4 * 16 + 16) / 64.0F;
        float var14 = (var10 / 4 * 16 + 0) / 64.0F;
        float var15 = (var10 / 4 * 16 + 16) / 64.0F;
        float var16 = 1.0F;
        float var17 = 0.5F;
        float var18 = 0.25F;
        int var19 = var1.getLightLevel(var9);
        int var20 = var19 % 65536;
        int var21 = var19 / 65536;
        GLX.multiTexCoord2f(GLX.GL_TEXTURE1, var20 / 1.0F, var21 / 1.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var26 = 255.0F;
        float var27 = (var1.renderTicks + var9) / 2.0F;
        var21 = (int)((MathHelper.sin(var27 + 0.0F) + 1.0F) * 0.5F * var26);
        int var22 = (int)var26;
        int var23 = (int)((MathHelper.sin(var27 + (float) (Math.PI * 4.0 / 3.0)) + 1.0F) * 0.1F * var26);
        int var24 = var21 << 16 | var22 << 8 | var23;
        GL11.glRotatef(180.0F - this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-this.dispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
        float var25 = 0.3F;
        GL11.glScalef(var25, var25, var25);
        var11.begin();
        var11.color(var24, 128);
        var11.normal(0.0F, 1.0F, 0.0F);
        var11.vertex(0.0F - var17, 0.0F - var18, 0.0, var12, var15);
        var11.vertex(var16 - var17, 0.0F - var18, 0.0, var13, var15);
        var11.vertex(var16 - var17, 1.0F - var18, 0.0, var13, var14);
        var11.vertex(0.0F - var17, 1.0F - var18, 0.0, var12, var14);
        var11.end();
        GL11.glDisable(3042);
        GL11.glDisable(32826);
        GL11.glPopMatrix();
    }
}

