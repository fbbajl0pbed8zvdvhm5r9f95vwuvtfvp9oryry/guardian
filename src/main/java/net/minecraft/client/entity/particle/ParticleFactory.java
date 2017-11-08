package net.minecraft.client.entity.particle;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public interface ParticleFactory<T extends ParticleOptions<T>> {
    @Nullable
    Particle create(T particleOptions, World world, double d, double e, double f, double g, double h, double i);
}

