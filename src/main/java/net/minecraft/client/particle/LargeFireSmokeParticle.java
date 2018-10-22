package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4343;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class LargeFireSmokeParticle extends FireSmokeParticle {
    protected LargeFireSmokeParticle(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f, g, h, i, 2.5F);
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<class_4343> {
        public Particle method_19009(class_4343 particleType, World world, double d, double e, double f, double g, double h, double i) {
            return new LargeFireSmokeParticle(world, d, e, f, g, h, i);
        }
    }
}

