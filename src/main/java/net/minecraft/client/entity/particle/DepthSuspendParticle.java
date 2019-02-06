package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.unmapped.C_2206606;
import net.minecraft.unmapped.C_3465323;
import net.minecraft.unmapped.C_3535095;
import net.minecraft.unmapped.C_9201077;
import net.minecraft.unmapped.C_9875924;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class DepthSuspendParticle extends C_3465323 {
    private DepthSuspendParticle(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f, g, h, i);
        float j = this.random.nextFloat() * 0.1F + 0.2F;
        this.red = j;
        this.green = j;
        this.blue = j;
        this.setShape(0.02F, 0.02F);
        this.f_2472743 = this.f_2472743 * (this.random.nextFloat() * 0.6F + 0.5F);
        this.velocityX *= 0.02F;
        this.velocityY *= 0.02F;
        this.velocityZ *= 0.02F;
        this.lifetime = (int)(20.0 / (Math.random() * 0.8 + 0.2));
    }

    @Override
    public C_2206606 m_7185001() {
        return C_2206606.f_2208636;
    }

    @Override
    public void move(double d, double e, double f) {
        this.setShape(this.getShape().moved(d, e, f));
        this.setPosFromShape();
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.lifetime-- <= 0) {
            this.remove();
        } else {
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= 0.99;
            this.velocityY *= 0.99;
            this.velocityZ *= 0.99;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_7791630 implements ParticleFactory<SimpleParticleType> {
        private final C_9875924 f_7089020;

        public C_7791630(C_9201077 c_9201077) {
            this.f_7089020 = c_9201077.m_6444482(C_3535095.f_1631177);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            DepthSuspendParticle depthSuspendParticle = new DepthSuspendParticle(world, d, e, f, g, h, i);
            depthSuspendParticle.m_2412347(this.f_7089020);
            depthSuspendParticle.setColor(1.0F, 1.0F, 1.0F);
            depthSuspendParticle.setLifetime(3 + world.getRandom().nextInt(5));
            return depthSuspendParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class DolphinFactory implements ParticleFactory<SimpleParticleType> {
        private final C_9875924 f_6830128;

        public DolphinFactory(C_9201077 c_9201077) {
            this.f_6830128 = c_9201077.m_6444482(C_3535095.f_6401604);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            DepthSuspendParticle depthSuspendParticle = new DepthSuspendParticle(world, d, e, f, g, h, i);
            depthSuspendParticle.setColor(0.3F, 0.5F, 1.0F);
            depthSuspendParticle.m_2412347(this.f_6830128);
            depthSuspendParticle.setAlpha(1.0F - world.random.nextFloat() * 0.7F);
            depthSuspendParticle.setLifetime(depthSuspendParticle.getLifetime() / 2);
            return depthSuspendParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_9875924 f_6399254;

        public Factory(C_9201077 c_9201077) {
            this.f_6399254 = c_9201077.m_6444482(C_3535095.f_6401604);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            DepthSuspendParticle depthSuspendParticle = new DepthSuspendParticle(world, d, e, f, g, h, i);
            depthSuspendParticle.m_2412347(this.f_6399254);
            return depthSuspendParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class HappyFactory implements ParticleFactory<SimpleParticleType> {
        private final C_9875924 f_3821807;

        public HappyFactory(C_9201077 c_9201077) {
            this.f_3821807 = c_9201077.m_6444482(C_3535095.f_1631177);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            DepthSuspendParticle depthSuspendParticle = new DepthSuspendParticle(world, d, e, f, g, h, i);
            depthSuspendParticle.m_2412347(this.f_3821807);
            depthSuspendParticle.setColor(1.0F, 1.0F, 1.0F);
            return depthSuspendParticle;
        }
    }
}

