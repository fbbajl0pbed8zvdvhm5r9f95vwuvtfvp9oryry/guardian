package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.unmapped.C_27478844;
import net.minecraft.unmapped.C_36462708;
import net.minecraft.unmapped.C_47379217;
import net.minecraft.unmapped.C_82176092;
import net.minecraft.unmapped.C_89347655;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class DepthSuspendParticle extends C_36462708 {
    private DepthSuspendParticle(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f, g, h, i);
        float j = this.random.nextFloat() * 0.1F + 0.2F;
        this.red = j;
        this.green = j;
        this.blue = j;
        this.setShape(0.02F, 0.02F);
        this.f_76916121 = this.f_76916121 * (this.random.nextFloat() * 0.6F + 0.5F);
        this.velocityX *= 0.02F;
        this.velocityY *= 0.02F;
        this.velocityZ *= 0.02F;
        this.lifetime = (int)(20.0 / (Math.random() * 0.8 + 0.2));
    }

    @Override
    public C_47379217 m_14529142() {
        return C_47379217.f_61215766;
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
    public static class C_71497934 implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_54136215;

        public C_71497934(C_82176092 c_82176092) {
            this.f_54136215 = c_82176092.m_49994395(C_27478844.f_33689738);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            DepthSuspendParticle depthSuspendParticle = new DepthSuspendParticle(world, d, e, f, g, h, i);
            depthSuspendParticle.m_63049113(this.f_54136215);
            depthSuspendParticle.setColor(1.0F, 1.0F, 1.0F);
            depthSuspendParticle.setLifetime(3 + world.getRandom().nextInt(5));
            return depthSuspendParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class DolphinFactory implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_39942373;

        public DolphinFactory(C_82176092 c_82176092) {
            this.f_39942373 = c_82176092.m_49994395(C_27478844.f_25747752);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            DepthSuspendParticle depthSuspendParticle = new DepthSuspendParticle(world, d, e, f, g, h, i);
            depthSuspendParticle.setColor(0.3F, 0.5F, 1.0F);
            depthSuspendParticle.m_63049113(this.f_39942373);
            depthSuspendParticle.setAlpha(1.0F - world.random.nextFloat() * 0.7F);
            depthSuspendParticle.setLifetime(depthSuspendParticle.getLifetime() / 2);
            return depthSuspendParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_32308940;

        public Factory(C_82176092 c_82176092) {
            this.f_32308940 = c_82176092.m_49994395(C_27478844.f_25747752);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            DepthSuspendParticle depthSuspendParticle = new DepthSuspendParticle(world, d, e, f, g, h, i);
            depthSuspendParticle.m_63049113(this.f_32308940);
            return depthSuspendParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class HappyFactory implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_87332639;

        public HappyFactory(C_82176092 c_82176092) {
            this.f_87332639 = c_82176092.m_49994395(C_27478844.f_33689738);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            DepthSuspendParticle depthSuspendParticle = new DepthSuspendParticle(world, d, e, f, g, h, i);
            depthSuspendParticle.m_63049113(this.f_87332639);
            depthSuspendParticle.setColor(1.0F, 1.0F, 1.0F);
            return depthSuspendParticle;
        }
    }
}

