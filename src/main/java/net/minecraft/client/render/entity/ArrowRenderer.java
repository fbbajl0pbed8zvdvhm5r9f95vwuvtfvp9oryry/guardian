package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ArrowRenderer extends EntityRenderer<AbstractArrowEntity> {
    public static final Identifier ARROW_LOCATION = new Identifier("textures/entity/projectiles/arrow.png");
    public static final Identifier TIPPED_ARROW_LOCATION = new Identifier("textures/entity/projectiles/tipped_arrow.png");
    public static final Identifier f_51043531 = new Identifier("textures/entity/projectiles/spectral_arrow.png");
    private final Identifier f_83623061;

    public ArrowRenderer(EntityRenderDispatcher entityRenderDispatcher, Identifier identifier) {
        super(entityRenderDispatcher);
        this.f_83623061 = identifier;
    }

    public void render(AbstractArrowEntity abstractArrowEntity, double d, double e, double f, float g, float h) {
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
        GL11.glNormal3f(r, 0.0F, 0.0F);
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(-7.0, -2.0, -2.0).texture(n, p).nextVertex();
        bufferBuilder.vertex(-7.0, -2.0, 2.0).texture(o, p).nextVertex();
        bufferBuilder.vertex(-7.0, 2.0, 2.0).texture(o, q).nextVertex();
        bufferBuilder.vertex(-7.0, 2.0, -2.0).texture(n, q).nextVertex();
        tesselator.end();
        GL11.glNormal3f(-r, 0.0F, 0.0F);
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(-7.0, 2.0, -2.0).texture(n, p).nextVertex();
        bufferBuilder.vertex(-7.0, 2.0, 2.0).texture(o, p).nextVertex();
        bufferBuilder.vertex(-7.0, -2.0, 2.0).texture(o, q).nextVertex();
        bufferBuilder.vertex(-7.0, -2.0, -2.0).texture(n, q).nextVertex();
        tesselator.end();

        for (int u = 0; u < 4; u++) {
            GlStateManager.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
            GL11.glNormal3f(0.0F, 0.0F, r);
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
            bufferBuilder.vertex(-8.0, -2.0, 0.0).texture(j, l).nextVertex();
            bufferBuilder.vertex(8.0, -2.0, 0.0).texture(k, l).nextVertex();
            bufferBuilder.vertex(8.0, 2.0, 0.0).texture(k, m).nextVertex();
            bufferBuilder.vertex(-8.0, 2.0, 0.0).texture(j, m).nextVertex();
            tesselator.end();
        }

        GlStateManager.disableRescaleNormal();
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
        super.render(abstractArrowEntity, d, e, f, g, h);
    }

    protected Identifier getTextureLocation(AbstractArrowEntity abstractArrowEntity) {
        return this.f_83623061;
    }
}

