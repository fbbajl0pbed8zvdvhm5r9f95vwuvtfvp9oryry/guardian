package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.GuardianModel;
import net.minecraft.client.renderer.culling.Culler;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class GuardianRenderer extends MobRenderer<Guardian, GuardianModel> {
    private static final ResourceLocation GUARDIAN_LOCATION = new ResourceLocation("textures/entity/guardian.png");
    private static final ResourceLocation GUARDIAN_BEAM_LOCATION = new ResourceLocation("textures/entity/guardian_beam.png");

    public GuardianRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        this(entityRenderDispatcher, 0.5F);
    }

    protected GuardianRenderer(EntityRenderDispatcher entityRenderDispatcher, float f) {
        super(entityRenderDispatcher, new GuardianModel(), f);
    }

    public boolean shouldRender(Guardian guardian, Culler culler, double d, double e, double f) {
        if (super.shouldRender((Mob)guardian, culler, d, e, f)) {
            return true;
        } else {
            if (guardian.hasActiveAttackTarget()) {
                LivingEntity livingEntity = guardian.getActiveAttackTarget();
                if (livingEntity != null) {
                    Vec3 vec3 = this.getPosition(livingEntity, (double)livingEntity.getBbHeight() * 0.5, 1.0F);
                    Vec3 vec32 = this.getPosition(guardian, (double)guardian.getEyeHeight(), 1.0F);
                    if (culler.isVisible(new AABB(vec32.x, vec32.y, vec32.z, vec3.x, vec3.y, vec3.z))) {
                        return true;
                    }
                }
            }

            return false;
        }
    }

    private Vec3 getPosition(LivingEntity livingEntity, double d, float f) {
        double e = Mth.lerp((double)f, livingEntity.xOld, livingEntity.x);
        double g = Mth.lerp((double)f, livingEntity.yOld, livingEntity.y) + d;
        double h = Mth.lerp((double)f, livingEntity.zOld, livingEntity.z);
        return new Vec3(e, g, h);
    }

    public void render(Guardian guardian, double d, double e, double f, float g, float h) {
        super.render((Mob)guardian, d, e, f, g, h);
        LivingEntity livingEntity = guardian.getActiveAttackTarget();
        if (livingEntity != null) {
            float i = guardian.getAttackAnimationScale(h);
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.getBuilder();
            this.bindTexture(GUARDIAN_BEAM_LOCATION);
            GlStateManager.texParameter(3553, 10242, 10497);
            GlStateManager.texParameter(3553, 10243, 10497);
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            GlStateManager.disableBlend();
            GlStateManager.depthMask(true);
            float j = 240.0F;
            GLX.glMultiTexCoord2f(GLX.GL_TEXTURE1, 240.0F, 240.0F);
            GlStateManager.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
            float k = (float)guardian.level.getGameTime() + h;
            float l = k * 0.5F % 1.0F;
            float m = guardian.getEyeHeight();
            GlStateManager.pushMatrix();
            GlStateManager.translatef((float)d, (float)e + m, (float)f);
            Vec3 vec3 = this.getPosition(livingEntity, (double)livingEntity.getBbHeight() * 0.5, h);
            Vec3 vec32 = this.getPosition(guardian, (double)m, h);
            Vec3 vec33 = vec3.subtract(vec32);
            double n = vec33.length() + 1.0;
            vec33 = vec33.normalize();
            float o = (float)Math.acos(vec33.y);
            float p = (float)Math.atan2(vec33.z, vec33.x);
            GlStateManager.rotatef((1.5707964F - p) * 57.295776F, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotatef(o * 57.295776F, 1.0F, 0.0F, 0.0F);
            int q = true;
            double r = (double)k * 0.05 * -1.5;
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
            float s = i * i;
            int t = 64 + (int)(s * 191.0F);
            int u = 32 + (int)(s * 191.0F);
            int v = 128 - (int)(s * 64.0F);
            double w = 0.2;
            double x = 0.282;
            double y = 0.0 + Math.cos(r + 2.356194490192345) * 0.282;
            double z = 0.0 + Math.sin(r + 2.356194490192345) * 0.282;
            double ab = 0.0 + Math.cos(r + 0.7853981633974483) * 0.282;
            double bb = 0.0 + Math.sin(r + 0.7853981633974483) * 0.282;
            double cb = 0.0 + Math.cos(r + 3.9269908169872414) * 0.282;
            double db = 0.0 + Math.sin(r + 3.9269908169872414) * 0.282;
            double eb = 0.0 + Math.cos(r + 5.497787143782138) * 0.282;
            double fb = 0.0 + Math.sin(r + 5.497787143782138) * 0.282;
            double gb = 0.0 + Math.cos(r + Math.PI) * 0.2;
            double hb = 0.0 + Math.sin(r + Math.PI) * 0.2;
            double ib = 0.0 + Math.cos(r + 0.0) * 0.2;
            double jb = 0.0 + Math.sin(r + 0.0) * 0.2;
            double kb = 0.0 + Math.cos(r + 1.5707963267948966) * 0.2;
            double lb = 0.0 + Math.sin(r + 1.5707963267948966) * 0.2;
            double mb = 0.0 + Math.cos(r + 4.71238898038469) * 0.2;
            double nb = 0.0 + Math.sin(r + 4.71238898038469) * 0.2;
            double pb = 0.0;
            double qb = 0.4999;
            double rb = (double)(-1.0F + l);
            double sb = n * 2.5 + rb;
            bufferBuilder.vertex(gb, n, hb).uv(0.4999, sb).color(t, u, v, 255).endVertex();
            bufferBuilder.vertex(gb, 0.0, hb).uv(0.4999, rb).color(t, u, v, 255).endVertex();
            bufferBuilder.vertex(ib, 0.0, jb).uv(0.0, rb).color(t, u, v, 255).endVertex();
            bufferBuilder.vertex(ib, n, jb).uv(0.0, sb).color(t, u, v, 255).endVertex();
            bufferBuilder.vertex(kb, n, lb).uv(0.4999, sb).color(t, u, v, 255).endVertex();
            bufferBuilder.vertex(kb, 0.0, lb).uv(0.4999, rb).color(t, u, v, 255).endVertex();
            bufferBuilder.vertex(mb, 0.0, nb).uv(0.0, rb).color(t, u, v, 255).endVertex();
            bufferBuilder.vertex(mb, n, nb).uv(0.0, sb).color(t, u, v, 255).endVertex();
            double tb = 0.0;
            if (guardian.tickCount % 2 == 0) {
                tb = 0.5;
            }

            bufferBuilder.vertex(y, n, z).uv(0.5, tb + 0.5).color(t, u, v, 255).endVertex();
            bufferBuilder.vertex(ab, n, bb).uv(1.0, tb + 0.5).color(t, u, v, 255).endVertex();
            bufferBuilder.vertex(eb, n, fb).uv(1.0, tb).color(t, u, v, 255).endVertex();
            bufferBuilder.vertex(cb, n, db).uv(0.5, tb).color(t, u, v, 255).endVertex();
            tesselator.end();
            GlStateManager.popMatrix();
        }

    }

    protected ResourceLocation getTextureLocation(Guardian guardian) {
        return GUARDIAN_LOCATION;
    }
}

