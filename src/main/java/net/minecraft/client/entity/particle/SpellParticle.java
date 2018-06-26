package net.minecraft.client.entity.particle;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class SpellParticle extends Particle {
    private static final Random RANDOM = new Random();
    private int miscTexOffset = 128;

    protected SpellParticle(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f, 0.5 - RANDOM.nextDouble(), h, 0.5 - RANDOM.nextDouble());
        this.velocityY *= 0.2F;
        if (g == 0.0 && i == 0.0) {
            this.velocityX *= 0.1F;
            this.velocityZ *= 0.1F;
        }

        this.size *= 0.75F;
        this.lifetime = (int)(8.0 / (Math.random() * 0.8 + 0.2));
        this.hasPhysics = false;
    }

    @Override
    public boolean hasNoDepth() {
        return true;
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        }

        this.setTextureCoordinates(this.miscTexOffset + 7 - this.age * 8 / this.lifetime);
        this.velocityY += 0.004;
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        if (this.y == this.lastY) {
            this.velocityX *= 1.1;
            this.velocityZ *= 1.1;
        }

        this.velocityX *= 0.96F;
        this.velocityY *= 0.96F;
        this.velocityZ *= 0.96F;
        if (this.onGround) {
            this.velocityX *= 0.7F;
            this.velocityZ *= 0.7F;
        }
    }

    public void setMiscTexOffset(int i) {
        this.miscTexOffset = i;
    }

    @Environment(EnvType.CLIENT)
    public static class AmbientFactory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            Particle particle = new SpellParticle(world, d, e, f, g, h, i);
            particle.setAlpha(0.15F);
            particle.setColor((float)g, (float)h, (float)i);
            return particle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class EffectFactory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            Particle particle = new SpellParticle(world, d, e, f, g, h, i);
            particle.setColor((float)g, (float)h, (float)i);
            return particle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new SpellParticle(world, d, e, f, g, h, i);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class InstantEffectFactory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            Particle particle = new SpellParticle(world, d, e, f, g, h, i);
            ((SpellParticle)particle).setMiscTexOffset(144);
            return particle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class WitchFactory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            Particle particle = new SpellParticle(world, d, e, f, g, h, i);
            ((SpellParticle)particle).setMiscTexOffset(144);
            float j = world.random.nextFloat() * 0.5F + 0.35F;
            particle.setColor(1.0F * j, 0.0F * j, 1.0F * j);
            return particle;
        }
    }
}

