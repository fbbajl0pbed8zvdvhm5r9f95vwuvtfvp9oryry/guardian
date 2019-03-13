package net.minecraft.client.entity.particle;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.ElderGuardianEntity;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.unmapped.C_2206606;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class MobAppearanceParticle extends Particle {
    private LivingEntity mob;

    private MobAppearanceParticle(World world, double d, double e, double f) {
        super(world, d, e, f);
        this.gravity = 0.0F;
        this.lifetime = 30;
    }

    @Override
    public C_2206606 m_7185001() {
        return C_2206606.f_5866460;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.mob == null) {
            ElderGuardianEntity elderGuardianEntity = EntityType.ELDER_GUARDIAN.create(this.world);
            elderGuardianEntity.setElderGhost();
            this.mob = elderGuardianEntity;
        }
    }

    @Override
    public void render(BufferBuilder bufferBuilder, Camera camera, float f, float g, float h, float i, float j, float k) {
        if (this.mob != null) {
            EntityRenderDispatcher entityRenderDispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
            entityRenderDispatcher.setCameraPos(Particle.lerpCameraX, Particle.lerpCameraY, Particle.lerpCameraZ);
            float l = 1.0F / ElderGuardianEntity.f_6065828;
            float m = (this.age + f) / this.lifetime;
            GlStateManager.depthMask(true);
            GlStateManager.enableBlend();
            GlStateManager.enableDepthTest();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            float n = 240.0F;
            GLX.glMultiTexCoord2f(GLX.GL_TEXTURE1, 240.0F, 240.0F);
            GlStateManager.pushMatrix();
            float o = 0.05F + 0.5F * MathHelper.sin(m * (float) Math.PI);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, o);
            GlStateManager.translatef(0.0F, 1.8F, 0.0F);
            GlStateManager.rotatef(180.0F - camera.m_9688554(), 0.0F, 1.0F, 0.0F);
            GlStateManager.rotatef(60.0F - 150.0F * m - camera.m_8023207(), 1.0F, 0.0F, 0.0F);
            GlStateManager.translatef(0.0F, -0.4F, -1.5F);
            GlStateManager.scalef(l, l, l);
            this.mob.yaw = 0.0F;
            this.mob.headYaw = 0.0F;
            this.mob.lastYaw = 0.0F;
            this.mob.lastHeadYaw = 0.0F;
            entityRenderDispatcher.render(this.mob, 0.0, 0.0, 0.0, 0.0F, f, false);
            GlStateManager.popMatrix();
            GlStateManager.enableDepthTest();
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new MobAppearanceParticle(world, d, e, f);
        }
    }
}

