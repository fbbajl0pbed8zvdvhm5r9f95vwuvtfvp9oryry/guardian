package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class DepthSuspendParticle extends Particle {
    protected DepthSuspendParticle(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f, g, h, i);
        float j = this.random.nextFloat() * 0.1F + 0.2F;
        this.red = j;
        this.green = j;
        this.blue = j;
        this.setTextureCoordinates(0);
        this.setShape(0.02F, 0.02F);
        this.size = this.size * (this.random.nextFloat() * 0.6F + 0.5F);
        this.velocityX *= 0.02F;
        this.velocityY *= 0.02F;
        this.velocityZ *= 0.02F;
        this.lifetime = (int)(20.0 / (Math.random() * 0.8 + 0.2));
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
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        this.velocityX *= 0.99;
        this.velocityY *= 0.99;
        this.velocityZ *= 0.99;
        if (this.lifetime-- <= 0) {
            this.remove();
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_71497934 implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            Particle particle = new DepthSuspendParticle(world, d, e, f, g, h, i);
            particle.setTextureCoordinates(82);
            particle.setColor(1.0F, 1.0F, 1.0F);
            particle.setLifetime(3 + world.getRandom().nextInt(5));
            return particle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class DolphinFactory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            Particle particle = new DepthSuspendParticle(world, d, e, f, g, h, i);
            particle.setColor(0.3F, 0.5F, 1.0F);
            particle.setAlpha(1.0F - world.random.nextFloat() * 0.7F);
            particle.setLifetime(particle.getLifetime() / 2);
            return particle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new DepthSuspendParticle(world, d, e, f, g, h, i);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class HappyFactory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            Particle particle = new DepthSuspendParticle(world, d, e, f, g, h, i);
            particle.setTextureCoordinates(82);
            particle.setColor(1.0F, 1.0F, 1.0F);
            return particle;
        }
    }
}

