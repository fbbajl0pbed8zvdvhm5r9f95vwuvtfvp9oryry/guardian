package net.minecraft.world.biome.context;

import net.minecraft.world.gen.noise.ImprovedNoise;

public interface Context {
    int nextInt(int i);

    ImprovedNoise getBiomeNoise();
}

