package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.renderer.system.GLX;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.ElderGuardianEntity;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class MobAppearanceParticle extends Particle {
    private LivingEntity mob;

    protected MobAppearanceParticle(World world, double d, double e, double f) {
        super(world, d, e, f, 0.0, 0.0, 0.0);
        this.red = 1.0F;
        this.green = 1.0F;
        this.blue = 1.0F;
        this.velocityX = 0.0;
        this.velocityY = 0.0;
        this.velocityZ = 0.0;
        this.gravity = 0.0F;
        this.lifetime = 30;
    }

    @Override
    public int getAtlasType() {
        return 3;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.mob == null) {
            ElderGuardianEntity elderGuardianEntity = new ElderGuardianEntity(this.world);
            elderGuardianEntity.setElderGhost();
            this.mob = elderGuardianEntity;
        }
    }

    @Override
    public void render(BufferBuilder bufferBuilder, Entity entity, float f, float g, float h, float i, float j, float k) {
        if (this.mob != null) {
            EntityRenderDispatcher entityRenderDispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
            entityRenderDispatcher.setCameraPos(Particle.lerpCameraX, Particle.lerpCameraY, Particle.lerpCameraZ);
            float l = 0.42553192F;
            float m = (this.age + f) / this.lifetime;
            GlStateManager.depthMask(true);
            GlStateManager.enableBlend();
            GlStateManager.enableDepthTest();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            float n = 240.0F;
            GLX.multiTexCoord2f(GLX.GL_TEXTURE1, 240.0F, 240.0F);
            GlStateManager.m_55305366();
            float o = 0.05F + 0.5F * MathHelper.sin(m * (float) Math.PI);
            GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, o);
            GlStateManager.m_36201038(0.0F, 1.8F, 0.0F);
            GlStateManager.m_51248307(180.0F - entity.yaw, 0.0F, 1.0F, 0.0F);
            GlStateManager.m_51248307(60.0F - 150.0F * m - entity.pitch, 1.0F, 0.0F, 0.0F);
            GlStateManager.m_36201038(0.0F, -0.4F, -1.5F);
            GlStateManager.m_77345436(0.42553192F, 0.42553192F, 0.42553192F);
            this.mob.yaw = 0.0F;
            this.mob.headYaw = 0.0F;
            this.mob.lastYaw = 0.0F;
            this.mob.lastHeadYaw = 0.0F;
            entityRenderDispatcher.render(this.mob, 0.0, 0.0, 0.0, 0.0F, f, false);
            GlStateManager.m_23590488();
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

