package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ExperienceOrbRenderer extends EntityRenderer<ExperienceOrbEntity> {
    private static final Identifier EXPERIENCE_ORB_LOCATION = new Identifier("textures/entity/experience_orb.png");

    public ExperienceOrbRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
        this.shadowSize = 0.15F;
        this.shadowDarkness = 0.75F;
    }

    public void render(ExperienceOrbEntity experienceOrbEntity, double d, double e, double f, float g, float h) {
        if (!this.solidRender && Minecraft.getInstance().getEntityRenderDispatcher().options != null) {
            GlStateManager.pushMatrix();
            GlStateManager.translatef((float)d, (float)e, (float)f);
            this.bindTexture(experienceOrbEntity);
            Lighting.turnOn();
            int i = experienceOrbEntity.getSize();
            float j = (i % 4 * 16 + 0) / 64.0F;
            float k = (i % 4 * 16 + 16) / 64.0F;
            float l = (i / 4 * 16 + 0) / 64.0F;
            float m = (i / 4 * 16 + 16) / 64.0F;
            float n = 1.0F;
            float o = 0.5F;
            float p = 0.25F;
            int q = experienceOrbEntity.getLightLevel();
            int r = q % 65536;
            int s = q / 65536;
            GLX.glMultiTexCoord2f(GLX.GL_TEXTURE1, r, s);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            float t = 255.0F;
            float u = (experienceOrbEntity.renderTicks + h) / 2.0F;
            int v = (int)((MathHelper.sin(u + 0.0F) + 1.0F) * 0.5F * 255.0F);
            int w = 255;
            int x = (int)((MathHelper.sin(u + (float) (Math.PI * 4.0 / 3.0)) + 1.0F) * 0.1F * 255.0F);
            GlStateManager.translatef(0.0F, 0.1F, 0.0F);
            GlStateManager.rotatef(180.0F - this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotatef((this.dispatcher.options.perspective == 2 ? -1 : 1) * -this.dispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
            float y = 0.3F;
            GlStateManager.scalef(0.3F, 0.3F, 0.3F);
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder bufferBuilder = tessellator.getBuffer();
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
            bufferBuilder.vertex(-0.5, -0.25, 0.0).texture(j, m).color(v, 255, x, 128).normal(0.0F, 1.0F, 0.0F).nextVertex();
            bufferBuilder.vertex(0.5, -0.25, 0.0).texture(k, m).color(v, 255, x, 128).normal(0.0F, 1.0F, 0.0F).nextVertex();
            bufferBuilder.vertex(0.5, 0.75, 0.0).texture(k, l).color(v, 255, x, 128).normal(0.0F, 1.0F, 0.0F).nextVertex();
            bufferBuilder.vertex(-0.5, 0.75, 0.0).texture(j, l).color(v, 255, x, 128).normal(0.0F, 1.0F, 0.0F).nextVertex();
            tessellator.end();
            GlStateManager.disableBlend();
            GlStateManager.disableRescaleNormal();
            GlStateManager.popMatrix();
            super.render(experienceOrbEntity, d, e, f, g, h);
        }
    }

    protected Identifier getTextureLocation(ExperienceOrbEntity experienceOrbEntity) {
        return EXPERIENCE_ORB_LOCATION;
    }
}

