package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VisibleRegion;
import net.minecraft.client.render.entity.model.GuardianEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BoundingBox;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class GuardianEntityRenderer extends MobEntityRenderer<GuardianEntity, GuardianEntityModel> {
    private static final Identifier SKIN = new Identifier("textures/entity/guardian.png");
    private static final Identifier EXPLOSION_BEAM_TEX = new Identifier("textures/entity/guardian_beam.png");

    public GuardianEntityRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        this(entityRenderDispatcher, 0.5F);
    }

    protected GuardianEntityRenderer(EntityRenderDispatcher entityRenderDispatcher, float f) {
        super(entityRenderDispatcher, new GuardianEntityModel(), f);
    }

    public boolean method_3978(GuardianEntity guardianEntity, VisibleRegion visibleRegion, double d, double e, double f) {
        if (super.method_4068(guardianEntity, visibleRegion, d, e, f)) {
            return true;
        }

        if (guardianEntity.hasBeamTarget()) {
            LivingEntity livingEntity = guardianEntity.getBeamTarget();
            if (livingEntity != null) {
                Vec3d vec3d = this.fromLerpedPosition(livingEntity, livingEntity.getHeight() * 0.5, 1.0F);
                Vec3d vec3d2 = this.fromLerpedPosition(guardianEntity, guardianEntity.getStandingEyeHeight(), 1.0F);
                if (visibleRegion.intersects(new BoundingBox(vec3d2.x, vec3d2.y, vec3d2.z, vec3d.x, vec3d.y, vec3d.z))) {
                    return true;
                }
            }
        }

        return false;
    }

    private Vec3d fromLerpedPosition(LivingEntity livingEntity, double d, float f) {
        double e = MathHelper.lerp(f, livingEntity.prevRenderX, livingEntity.x);
        double g = MathHelper.lerp(f, livingEntity.prevRenderY, livingEntity.y) + d;
        double h = MathHelper.lerp(f, livingEntity.prevRenderZ, livingEntity.z);
        return new Vec3d(e, g, h);
    }

    public void method_3977(GuardianEntity guardianEntity, double d, double e, double f, float g, float h) {
        super.method_4072(guardianEntity, d, e, f, g, h);
        LivingEntity livingEntity = guardianEntity.getBeamTarget();
        if (livingEntity != null) {
            float i = guardianEntity.getBeamProgress(h);
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder bufferBuilder = tessellator.getBufferBuilder();
            this.bindTexture(EXPLOSION_BEAM_TEX);
            GlStateManager.texParameter(3553, 10242, 10497);
            GlStateManager.texParameter(3553, 10243, 10497);
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            GlStateManager.disableBlend();
            GlStateManager.depthMask(true);
            float j = 240.0F;
            GLX.glMultiTexCoord2f(GLX.GL_TEXTURE1, 240.0F, 240.0F);
            GlStateManager.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
            );
            float k = (float)guardianEntity.world.getTime() + h;
            float l = k * 0.5F % 1.0F;
            float m = guardianEntity.getStandingEyeHeight();
            GlStateManager.pushMatrix();
            GlStateManager.translatef((float)d, (float)e + m, (float)f);
            Vec3d vec3d = this.fromLerpedPosition(livingEntity, livingEntity.getHeight() * 0.5, h);
            Vec3d vec3d2 = this.fromLerpedPosition(guardianEntity, m, h);
            Vec3d vec3d3 = vec3d.subtract(vec3d2);
            double n = vec3d3.length() + 1.0;
            vec3d3 = vec3d3.normalize();
            float o = (float)Math.acos(vec3d3.y);
            float p = (float)Math.atan2(vec3d3.z, vec3d3.x);
            GlStateManager.rotatef(((float) (Math.PI / 2) - p) * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
            GlStateManager.rotatef(o * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
            int q = 1;
            double r = k * 0.05 * -1.5;
            bufferBuilder.begin(7, VertexFormats.POSITION_UV_COLOR);
            float s = i * i;
            int t = 64 + (int)(s * 191.0F);
            int u = 32 + (int)(s * 191.0F);
            int v = 128 - (int)(s * 64.0F);
            double w = 0.2;
            double x = 0.282;
            double y = 0.0 + Math.cos(r + (Math.PI * 3.0 / 4.0)) * 0.282;
            double z = 0.0 + Math.sin(r + (Math.PI * 3.0 / 4.0)) * 0.282;
            double ab = 0.0 + Math.cos(r + (Math.PI / 4)) * 0.282;
            double bb = 0.0 + Math.sin(r + (Math.PI / 4)) * 0.282;
            double cb = 0.0 + Math.cos(r + (Math.PI * 5.0 / 4.0)) * 0.282;
            double db = 0.0 + Math.sin(r + (Math.PI * 5.0 / 4.0)) * 0.282;
            double eb = 0.0 + Math.cos(r + (Math.PI * 7.0 / 4.0)) * 0.282;
            double fb = 0.0 + Math.sin(r + (Math.PI * 7.0 / 4.0)) * 0.282;
            double gb = 0.0 + Math.cos(r + Math.PI) * 0.2;
            double hb = 0.0 + Math.sin(r + Math.PI) * 0.2;
            double ib = 0.0 + Math.cos(r + 0.0) * 0.2;
            double jb = 0.0 + Math.sin(r + 0.0) * 0.2;
            double kb = 0.0 + Math.cos(r + (Math.PI / 2)) * 0.2;
            double lb = 0.0 + Math.sin(r + (Math.PI / 2)) * 0.2;
            double mb = 0.0 + Math.cos(r + (Math.PI * 3.0 / 2.0)) * 0.2;
            double nb = 0.0 + Math.sin(r + (Math.PI * 3.0 / 2.0)) * 0.2;
            double ob = n;
            double pb = 0.0;
            double qb = 0.4999;
            double rb = -1.0F + l;
            double sb = n * 2.5 + rb;
            bufferBuilder.vertex(gb, ob, hb).texture(0.4999, sb).color(t, u, v, 255).next();
            bufferBuilder.vertex(gb, 0.0, hb).texture(0.4999, rb).color(t, u, v, 255).next();
            bufferBuilder.vertex(ib, 0.0, jb).texture(0.0, rb).color(t, u, v, 255).next();
            bufferBuilder.vertex(ib, ob, jb).texture(0.0, sb).color(t, u, v, 255).next();
            bufferBuilder.vertex(kb, ob, lb).texture(0.4999, sb).color(t, u, v, 255).next();
            bufferBuilder.vertex(kb, 0.0, lb).texture(0.4999, rb).color(t, u, v, 255).next();
            bufferBuilder.vertex(mb, 0.0, nb).texture(0.0, rb).color(t, u, v, 255).next();
            bufferBuilder.vertex(mb, ob, nb).texture(0.0, sb).color(t, u, v, 255).next();
            double tb = 0.0;
            if (guardianEntity.age % 2 == 0) {
                tb = 0.5;
            }

            bufferBuilder.vertex(y, ob, z).texture(0.5, tb + 0.5).color(t, u, v, 255).next();
            bufferBuilder.vertex(ab, ob, bb).texture(1.0, tb + 0.5).color(t, u, v, 255).next();
            bufferBuilder.vertex(eb, ob, fb).texture(1.0, tb).color(t, u, v, 255).next();
            bufferBuilder.vertex(cb, ob, db).texture(0.5, tb).color(t, u, v, 255).next();
            tessellator.draw();
            GlStateManager.popMatrix();
        }
    }

    protected Identifier method_3976(GuardianEntity guardianEntity) {
        return SKIN;
    }
}

