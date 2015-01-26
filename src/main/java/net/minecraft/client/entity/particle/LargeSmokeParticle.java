package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class LargeSmokeParticle extends SmokeParticle {
    protected LargeSmokeParticle(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f, g, h, i, 2.5F);
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory {
        @Override
        public Particle create(int i, World world, double d, double e, double f, double g, double h, double j, int... is) {
            return new LargeSmokeParticle(world, d, e, f, g, h, j);
        }
    }
}

