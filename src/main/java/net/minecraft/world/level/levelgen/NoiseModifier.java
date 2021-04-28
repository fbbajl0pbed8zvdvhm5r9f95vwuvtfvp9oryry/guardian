package net.minecraft.world.level.levelgen;

@FunctionalInterface
public interface NoiseModifier {
    NoiseModifier PASSTHROUGH = (d, i, j, k) -> {
        return d;
    };

    double modifyNoise(double var1, int var3, int var4, int var5);
}

