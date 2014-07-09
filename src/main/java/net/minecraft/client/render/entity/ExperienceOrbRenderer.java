package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ExperienceOrbRenderer extends EntityRenderer {
    private static final Identifier EXPERIENCE_ORB_LOCATION = new Identifier("textures/entity/experience_orb.png");

    public ExperienceOrbRenderer(EntityRenderDispatcher var1) {
        super(var1);
        this.shadowSize = 0.15F;
        this.shadowDarkness = 0.75F;
    }

    public void render(ExperienceOrbEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GlStateManager.pushMatrix();
        GlStateManager.translatef((float)var2, (float)var4, (float)var6);
        this.bindTexture(var1);
        int var10 = var1.getSize();
        float var11 = (var10 % 4 * 16 + 0) / 64.0F;
        float var12 = (var10 % 4 * 16 + 16) / 64.0F;
        float var13 = (var10 / 4 * 16 + 0) / 64.0F;
        float var14 = (var10 / 4 * 16 + 16) / 64.0F;
        float var15 = 1.0F;
        float var16 = 0.5F;
        float var17 = 0.25F;
        int var18 = var1.getLightLevel(var9);
        int var19 = var18 % 65536;
        int var20 = var18 / 65536;
        GLX.multiTexCoord2f(GLX.GL_TEXTURE1, var19 / 1.0F, var20 / 1.0F);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var27 = 255.0F;
        float var28 = (var1.renderTicks + var9) / 2.0F;
        var20 = (int)((MathHelper.sin(var28 + 0.0F) + 1.0F) * 0.5F * var27);
        int var21 = (int)var27;
        int var22 = (int)((MathHelper.sin(var28 + (float) (Math.PI * 4.0 / 3.0)) + 1.0F) * 0.1F * var27);
        int var23 = var20 << 16 | var21 << 8 | var22;
        GlStateManager.rotatef(180.0F - this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(-this.dispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
        float var24 = 0.3F;
        GlStateManager.scalef(var24, var24, var24);
        Tesselator var25 = Tesselator.getInstance();
        BufferBuilder var26 = var25.getBuffer();
        var26.begin();
        var26.color(var23, 128);
        var26.normal(0.0F, 1.0F, 0.0F);
        var26.vertex(0.0F - var16, 0.0F - var17, 0.0, var11, var14);
        var26.vertex(var15 - var16, 0.0F - var17, 0.0, var12, var14);
        var26.vertex(var15 - var16, 1.0F - var17, 0.0, var12, var13);
        var26.vertex(0.0F - var16, 1.0F - var17, 0.0, var11, var13);
        var25.end();
        GlStateManager.disableBlend();
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTextureLocation(ExperienceOrbEntity var1) {
        return EXPERIENCE_ORB_LOCATION;
    }
}

