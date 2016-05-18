package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Culler;
import net.minecraft.client.render.model.entity.GuardianModel;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.GuardianEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class GuardianRenderer extends MobRenderer<GuardianEntity> {
    private static final Identifier GUARDIAN_LOCATION = new Identifier("textures/entity/guardian.png");
    private static final Identifier ELDER_GUARDIAN_TEXTURE = new Identifier("textures/entity/guardian_elder.png");
    private static final Identifier GUARDIAN_BEAM_LOCATION = new Identifier("textures/entity/guardian_beam.png");
    int version = ((GuardianModel)this.model).getVersion();

    public GuardianRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new GuardianModel(), 0.5F);
    }

    public boolean shouldRender(GuardianEntity guardianEntity, Culler culler, double d, double e, double f) {
        if (super.shouldRender(guardianEntity, culler, d, e, f)) {
            return true;
        }

        if (guardianEntity.hasBeamTarget()) {
            LivingEntity livingEntity = guardianEntity.getLaserTarget();
            if (livingEntity != null) {
                Vec3d vec3d = this.getLerpedPos(livingEntity, livingEntity.height * 0.5, 1.0F);
                Vec3d vec3d2 = this.getLerpedPos(guardianEntity, guardianEntity.getEyeHeight(), 1.0F);
                if (culler.isVisible(new Box(vec3d2.x, vec3d2.y, vec3d2.z, vec3d.x, vec3d.y, vec3d.z))) {
                    return true;
                }
            }
        }

        return false;
    }

    private Vec3d getLerpedPos(LivingEntity livingEntity, double d, float f) {
        double e = livingEntity.prevX + (livingEntity.x - livingEntity.prevX) * f;
        double g = d + livingEntity.prevY + (livingEntity.y - livingEntity.prevY) * f;
        double h = livingEntity.prevZ + (livingEntity.z - livingEntity.prevZ) * f;
        return new Vec3d(e, g, h);
    }

    public void render(GuardianEntity guardianEntity, double d, double e, double f, float g, float h) {
        if (this.version != ((GuardianModel)this.model).getVersion()) {
            this.model = new GuardianModel();
            this.version = ((GuardianModel)this.model).getVersion();
        }

        super.render(guardianEntity, d, e, f, g, h);
        LivingEntity livingEntity = guardianEntity.getLaserTarget();
        if (livingEntity != null) {
            float i = guardianEntity.getBeamProgress(h);
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.getBuffer();
            this.bindTexture(GUARDIAN_BEAM_LOCATION);
            GlStateManager.texParameter(3553, 10242, 10497);
            GlStateManager.texParameter(3553, 10243, 10497);
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            GlStateManager.disableBlend();
            GlStateManager.depthMask(true);
            float j = 240.0F;
            GLX.multiTexCoord2f(GLX.GL_TEXTURE1, 240.0F, 240.0F);
            GlStateManager.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
            );
            float k = (float)guardianEntity.world.getTime() + h;
            float l = k * 0.5F % 1.0F;
            float m = guardianEntity.getEyeHeight();
            GlStateManager.pushMatrix();
            GlStateManager.translatef((float)d, (float)e + m, (float)f);
            Vec3d vec3d = this.getLerpedPos(livingEntity, livingEntity.height * 0.5, h);
            Vec3d vec3d2 = this.getLerpedPos(guardianEntity, m, h);
            Vec3d vec3d3 = vec3d.subtract(vec3d2);
            double n = vec3d3.length() + 1.0;
            vec3d3 = vec3d3.normalize();
            float o = (float)Math.acos(vec3d3.y);
            float p = (float)Math.atan2(vec3d3.z, vec3d3.x);
            GlStateManager.rotatef(((float) (Math.PI / 2) + -p) * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
            GlStateManager.rotatef(o * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
            int q = 1;
            double r = k * 0.05 * -1.5;
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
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
            bufferBuilder.vertex(gb, ob, hb).texture(0.4999, sb).color(t, u, v, 255).nextVertex();
            bufferBuilder.vertex(gb, 0.0, hb).texture(0.4999, rb).color(t, u, v, 255).nextVertex();
            bufferBuilder.vertex(ib, 0.0, jb).texture(0.0, rb).color(t, u, v, 255).nextVertex();
            bufferBuilder.vertex(ib, ob, jb).texture(0.0, sb).color(t, u, v, 255).nextVertex();
            bufferBuilder.vertex(kb, ob, lb).texture(0.4999, sb).color(t, u, v, 255).nextVertex();
            bufferBuilder.vertex(kb, 0.0, lb).texture(0.4999, rb).color(t, u, v, 255).nextVertex();
            bufferBuilder.vertex(mb, 0.0, nb).texture(0.0, rb).color(t, u, v, 255).nextVertex();
            bufferBuilder.vertex(mb, ob, nb).texture(0.0, sb).color(t, u, v, 255).nextVertex();
            double tb = 0.0;
            if (guardianEntity.ticks % 2 == 0) {
                tb = 0.5;
            }

            bufferBuilder.vertex(y, ob, z).texture(0.5, tb + 0.5).color(t, u, v, 255).nextVertex();
            bufferBuilder.vertex(ab, ob, bb).texture(1.0, tb + 0.5).color(t, u, v, 255).nextVertex();
            bufferBuilder.vertex(eb, ob, fb).texture(1.0, tb).color(t, u, v, 255).nextVertex();
            bufferBuilder.vertex(cb, ob, db).texture(0.5, tb).color(t, u, v, 255).nextVertex();
            tesselator.end();
            GlStateManager.popMatrix();
        }
    }

    protected void applyScale(GuardianEntity guardianEntity, float f) {
        if (guardianEntity.isElder()) {
            GlStateManager.scalef(2.35F, 2.35F, 2.35F);
        }
    }

    protected Identifier getTextureLocation(GuardianEntity guardianEntity) {
        return guardianEntity.isElder() ? ELDER_GUARDIAN_TEXTURE : GUARDIAN_LOCATION;
    }
}

