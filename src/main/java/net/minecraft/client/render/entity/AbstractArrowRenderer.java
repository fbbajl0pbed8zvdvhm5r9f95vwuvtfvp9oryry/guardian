package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public abstract class AbstractArrowRenderer<T extends AbstractArrowEntity> extends EntityRenderer<T> {
    public AbstractArrowRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    public void render(T abstractArrowEntity, double d, double e, double f, float g, float h) {
        this.bindTexture(abstractArrowEntity);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        GlStateManager.disableLighting();
        GlStateManager.translatef((float)d, (float)e, (float)f);
        GlStateManager.rotatef(abstractArrowEntity.lastYaw + (abstractArrowEntity.yaw - abstractArrowEntity.lastYaw) * h - 90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(abstractArrowEntity.lastPitch + (abstractArrowEntity.pitch - abstractArrowEntity.lastPitch) * h, 0.0F, 0.0F, 1.0F);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        int i = 0;
        float j = 0.0F;
        float k = 0.5F;
        float l = (0 + i * 10) / 32.0F;
        float m = (5 + i * 10) / 32.0F;
        float n = 0.0F;
        float o = 0.15625F;
        float p = (5 + i * 10) / 32.0F;
        float q = (10 + i * 10) / 32.0F;
        float r = 0.05625F;
        GlStateManager.enableRescaleNormal();
        float s = abstractArrowEntity.shake - h;
        if (s > 0.0F) {
            float t = -MathHelper.sin(s * 3.0F) * s;
            GlStateManager.rotatef(t, 0.0F, 0.0F, 1.0F);
        }

        GlStateManager.rotatef(45.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.scalef(r, r, r);
        GlStateManager.translatef(-4.0F, 0.0F, 0.0F);
        if (this.solidRender) {
            GlStateManager.enableColorMaterial();
            GlStateManager.setupSolidRenderingTextureCombine(this.getTeamColor(abstractArrowEntity));
        }

        GlStateManager.normal3f(r, 0.0F, 0.0F);
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(-7.0, -2.0, -2.0).texture(n, p).nextVertex();
        bufferBuilder.vertex(-7.0, -2.0, 2.0).texture(o, p).nextVertex();
        bufferBuilder.vertex(-7.0, 2.0, 2.0).texture(o, q).nextVertex();
        bufferBuilder.vertex(-7.0, 2.0, -2.0).texture(n, q).nextVertex();
        tesselator.end();
        GlStateManager.normal3f(-r, 0.0F, 0.0F);
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(-7.0, 2.0, -2.0).texture(n, p).nextVertex();
        bufferBuilder.vertex(-7.0, 2.0, 2.0).texture(o, p).nextVertex();
        bufferBuilder.vertex(-7.0, -2.0, 2.0).texture(o, q).nextVertex();
        bufferBuilder.vertex(-7.0, -2.0, -2.0).texture(n, q).nextVertex();
        tesselator.end();

        for (int u = 0; u < 4; u++) {
            GlStateManager.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.normal3f(0.0F, 0.0F, r);
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
            bufferBuilder.vertex(-8.0, -2.0, 0.0).texture(j, l).nextVertex();
            bufferBuilder.vertex(8.0, -2.0, 0.0).texture(k, l).nextVertex();
            bufferBuilder.vertex(8.0, 2.0, 0.0).texture(k, m).nextVertex();
            bufferBuilder.vertex(-8.0, 2.0, 0.0).texture(j, m).nextVertex();
            tesselator.end();
        }

        if (this.solidRender) {
            GlStateManager.tearDownSolidRenderingTextureCombine();
            GlStateManager.disableColorMaterial();
        }

        GlStateManager.disableRescaleNormal();
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
        super.render(abstractArrowEntity, d, e, f, g, h);
    }
}

