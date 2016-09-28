package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class SpitParticle extends ExplosionParticle {
    protected SpitParticle(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f, g, h, i);
        this.gravity = 0.5F;
    }

    @Override
    public void tick() {
        super.tick();
        this.velocityY = this.velocityY - (0.004 + 0.04 * this.gravity);
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory {
        @Override
        public Particle create(int i, World world, double d, double e, double f, double g, double h, double j, int... is) {
            return new SpitParticle(world, d, e, f, g, h, j);
        }
    }
}

