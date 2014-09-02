package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ExperienceOrbEntityRenderer extends EntityRenderer {
    private static final Identifier TEXTURE = new Identifier("textures/entity/experience_orb.png");

    public ExperienceOrbEntityRenderer(EntityRenderDispatcher var1) {
        super(var1);
        this.shadowSize = 0.15F;
        this.shadowDarkness = 0.75F;
    }

    public void render(ExperienceOrbEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GlStateManager.pushMatrix();
        GlStateManager.translate((float)var2, (float)var4, (float)var6);
        this.bindTexture(var1);
        int var10 = var1.getOrbSize();
        float var11 = (var10 % 4 * 16 + 0) / 64.0F;
        float var12 = (var10 % 4 * 16 + 16) / 64.0F;
        float var13 = (var10 / 4 * 16 + 0) / 64.0F;
        float var14 = (var10 / 4 * 16 + 16) / 64.0F;
        float var15 = 1.0F;
        float var16 = 0.5F;
        float var17 = 0.25F;
        int var18 = var1.getLightmapCoordinates(var9);
        int var19 = var18 % 65536;
        int var20 = var18 / 65536;
        GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, var19 / 1.0F, var20 / 1.0F);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        float var27 = 255.0F;
        float var28 = (var1.renderTicks + var9) / 2.0F;
        var20 = (int)((MathHelper.sin(var28 + 0.0F) + 1.0F) * 0.5F * var27);
        int var21 = (int)var27;
        int var22 = (int)((MathHelper.sin(var28 + (float) (Math.PI * 4.0 / 3.0)) + 1.0F) * 0.1F * var27);
        int var23 = var20 << 16 | var21 << 8 | var22;
        GlStateManager.rotate(180.0F - this.dispatcher.yaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(-this.dispatcher.pitch, 1.0F, 0.0F, 0.0F);
        float var24 = 0.3F;
        GlStateManager.scale(var24, var24, var24);
        Tessellator var25 = Tessellator.getInstance();
        BufferBuilder var26 = var25.getBuffer();
        var26.method_21806();
        var26.method_21800(var23, 128);
        var26.method_21808(0.0F, 1.0F, 0.0F);
        var26.method_9728(0.0F - var16, 0.0F - var17, 0.0, var11, var14);
        var26.method_9728(var15 - var16, 0.0F - var17, 0.0, var12, var14);
        var26.method_9728(var15 - var16, 1.0F - var17, 0.0, var12, var13);
        var26.method_9728(0.0F - var16, 1.0F - var17, 0.0, var11, var13);
        var25.method_9927();
        GlStateManager.disableBlend();
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTexture(ExperienceOrbEntity var1) {
        return TEXTURE;
    }
}

