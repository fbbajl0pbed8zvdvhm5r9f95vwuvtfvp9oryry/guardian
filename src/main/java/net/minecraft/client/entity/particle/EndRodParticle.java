package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class EndRodParticle extends AnimatedParticle {
    public EndRodParticle(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f, 176, 8, -5.0E-4F);
        this.velocityX = g;
        this.velocityY = h;
        this.velocityZ = i;
        this.size *= 0.75F;
        this.lifetime = 60 + this.random.nextInt(12);
        this.setFadeColor(15916745);
    }

    @Override
    public void move(double d, double e, double f) {
        this.setShape(this.getShape().moved(d, e, f));
        this.setPosFromShape();
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new EndRodParticle(world, d, e, f, g, h, i);
        }
    }
}

