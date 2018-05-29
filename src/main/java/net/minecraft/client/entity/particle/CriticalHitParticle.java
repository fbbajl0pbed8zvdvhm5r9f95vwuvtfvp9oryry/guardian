package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class CriticalHitParticle extends Particle {
    private final float baseScale;

    protected CriticalHitParticle(World world, double d, double e, double f, double g, double h, double i) {
        this(world, d, e, f, g, h, i, 1.0F);
    }

    protected CriticalHitParticle(World world, double d, double e, double f, double g, double h, double i, float j) {
        super(world, d, e, f, 0.0, 0.0, 0.0);
        this.velocityX *= 0.1F;
        this.velocityY *= 0.1F;
        this.velocityZ *= 0.1F;
        this.velocityX += g * 0.4;
        this.velocityY += h * 0.4;
        this.velocityZ += i * 0.4;
        float k = (float)(Math.random() * 0.3F + 0.6F);
        this.red = k;
        this.green = k;
        this.blue = k;
        this.size *= 0.75F;
        this.size *= j;
        this.baseScale = this.size;
        this.lifetime = (int)(6.0 / (Math.random() * 0.8 + 0.6));
        this.lifetime = (int)(this.lifetime * j);
        this.lifetime = Math.max(this.lifetime, 1);
        this.hasPhysics = false;
        this.setTextureCoordinates(65);
        this.tick();
    }

    @Override
    public void render(BufferBuilder bufferBuilder, Entity entity, float f, float g, float h, float i, float j, float k) {
        float l = (this.age + f) / this.lifetime * 32.0F;
        l = MathHelper.clamp(l, 0.0F, 1.0F);
        this.size = this.baseScale * l;
        super.render(bufferBuilder, entity, f, g, h, i, j, k);
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        }

        this.move(this.velocityX, this.velocityY, this.velocityZ);
        this.green = (float)(this.green * 0.96);
        this.blue = (float)(this.blue * 0.9);
        this.velocityX *= 0.7F;
        this.velocityY *= 0.7F;
        this.velocityZ *= 0.7F;
        this.velocityY -= 0.02F;
        if (this.onGround) {
            this.velocityX *= 0.7F;
            this.velocityZ *= 0.7F;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class DamageFactory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            Particle particle = new CriticalHitParticle(world, d, e, f, g, h + 1.0, i, 1.0F);
            particle.setLifetime(20);
            particle.setTextureCoordinates(67);
            return particle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new CriticalHitParticle(world, d, e, f, g, h, i);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class MagicFactory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            Particle particle = new CriticalHitParticle(world, d, e, f, g, h, i);
            particle.setColor(particle.getRed() * 0.3F, particle.getGreen() * 0.8F, particle.getBlue());
            particle.incrementSpriteRow();
            return particle;
        }
    }
}

