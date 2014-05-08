package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public interface ParticleFactory {
    Particle create(int i, World world, double d, double e, double f, double g, double h, double j, int... is);
}

