package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.CameraView;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.entity.model.GuardianEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class GuardianEntityRenderer extends MobEntityRenderer<GuardianEntity> {
    private static final Identifier GUARDIAN_TEX = new Identifier("textures/entity/guardian.png");
    private static final Identifier ELDER_GUARDIAN_TEX = new Identifier("textures/entity/guardian_elder.png");
    private static final Identifier GUARDIAN_BEAM = new Identifier("textures/entity/guardian_beam.png");
    int field_11104 = ((GuardianEntityModel)this.model).method_9635();

    public GuardianEntityRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new GuardianEntityModel(), 0.5F);
    }

    public boolean shouldRender(GuardianEntity guardianEntity, CameraView cameraView, double d, double e, double f) {
        if (super.shouldRender(guardianEntity, cameraView, d, e, f)) {
            return true;
        }

        if (guardianEntity.hasBeamTarget()) {
            LivingEntity livingEntity = guardianEntity.getBeamTarget();
            if (livingEntity != null) {
                Vec3d vec3d = this.method_10214(livingEntity, livingEntity.height * 0.5, 1.0F);
                Vec3d vec3d2 = this.method_10214(guardianEntity, guardianEntity.getEyeHeight(), 1.0F);
                if (cameraView.isBoxInFrustum(new Box(vec3d2.x, vec3d2.y, vec3d2.z, vec3d.x, vec3d.y, vec3d.z))) {
                    return true;
                }
            }
        }

        return false;
    }

    private Vec3d method_10214(LivingEntity livingEntity, double d, float f) {
        double e = livingEntity.prevTickX + (livingEntity.x - livingEntity.prevTickX) * f;
        double g = d + livingEntity.prevTickY + (livingEntity.y - livingEntity.prevTickY) * f;
        double h = livingEntity.prevTickZ + (livingEntity.z - livingEntity.prevTickZ) * f;
        return new Vec3d(e, g, h);
    }

    public void render(GuardianEntity guardianEntity, double d, double e, double f, float g, float h) {
        if (this.field_11104 != ((GuardianEntityModel)this.model).method_9635()) {
            this.model = new GuardianEntityModel();
            this.field_11104 = ((GuardianEntityModel)this.model).method_9635();
        }

        super.render(guardianEntity, d, e, f, g, h);
        LivingEntity livingEntity = guardianEntity.getBeamTarget();
        if (livingEntity != null) {
            float i = guardianEntity.getBeamProgress(h);
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder bufferBuilder = tessellator.getBuffer();
            this.bindTexture(GUARDIAN_BEAM);
            GlStateManager.method_12294(3553, 10242, 10497);
            GlStateManager.method_12294(3553, 10243, 10497);
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            GlStateManager.disableBlend();
            GlStateManager.depthMask(true);
            float j = 240.0F;
            GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, 240.0F, 240.0F);
            GlStateManager.method_12288(
                GlStateManager.class_2870.SRC_ALPHA, GlStateManager.class_2866.ONE, GlStateManager.class_2870.ONE, GlStateManager.class_2866.ZERO
            );
            float k = (float)guardianEntity.world.getLastUpdateTime() + h;
            float l = k * 0.5F % 1.0F;
            float m = guardianEntity.getEyeHeight();
            GlStateManager.pushMatrix();
            GlStateManager.translate((float)d, (float)e + m, (float)f);
            Vec3d vec3d = this.method_10214(livingEntity, livingEntity.height * 0.5, h);
            Vec3d vec3d2 = this.method_10214(guardianEntity, m, h);
            Vec3d vec3d3 = vec3d.subtract(vec3d2);
            double n = vec3d3.length() + 1.0;
            vec3d3 = vec3d3.normalize();
            float o = (float)Math.acos(vec3d3.y);
            float p = (float)Math.atan2(vec3d3.z, vec3d3.x);
            GlStateManager.rotate(((float) (Math.PI / 2) + -p) * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(o * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
            int q = 1;
            double r = k * 0.05 * -1.5;
            bufferBuilder.begin(7, VertexFormats.POSITION_TEXTURE_COLOR);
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
            if (guardianEntity.ticksAlive % 2 == 0) {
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

    protected void scale(GuardianEntity guardianEntity, float f) {
        if (guardianEntity.isElder()) {
            GlStateManager.scale(2.35F, 2.35F, 2.35F);
        }
    }

    protected Identifier getTexture(GuardianEntity guardianEntity) {
        return guardianEntity.isElder() ? ELDER_GUARDIAN_TEX : GUARDIAN_TEX;
    }
}

