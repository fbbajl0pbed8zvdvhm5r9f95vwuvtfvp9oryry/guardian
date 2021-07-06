package net.minecraft.world.level.levelgen.synth;

import java.util.stream.IntStream;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.RandomSource;

/**
 * This class wraps three individual perlin noise octaves samplers.
 * It computes the octaves of the main noise, and then uses that as a linear interpolation value between the minimum and maximum limit noises.
 */
public class BlendedNoise {
    private final PerlinNoise minLimitNoise;
    private final PerlinNoise maxLimitNoise;
    private final PerlinNoise mainNoise;

    public BlendedNoise(PerlinNoise minLimitNoise, PerlinNoise maxLimitNoise, PerlinNoise mainNoise) {
        this.minLimitNoise = minLimitNoise;
        this.maxLimitNoise = maxLimitNoise;
        this.mainNoise = mainNoise;
    }

    public BlendedNoise(RandomSource randomSource) {
        this(
            new PerlinNoise(randomSource, IntStream.rangeClosed(-15, 0)),
            new PerlinNoise(randomSource, IntStream.rangeClosed(-15, 0)),
            new PerlinNoise(randomSource, IntStream.rangeClosed(-7, 0))
        );
    }

    public double sampleAndClampNoise(
        int x, int y, int z, double limitHorizontalScale, double limitVerticalScale, double mainHorizontalScale, double mainVerticalScale
    ) {
        double d = 0.0;
        double e = 0.0;
        double f = 0.0;
        boolean bl = true;
        double g = 1.0;

        for (int i = 0; i < 8; i++) {
            ImprovedNoise improvedNoise = this.mainNoise.getOctaveNoise(i);
            if (improvedNoise != null) {
                f += improvedNoise.noise(
                        PerlinNoise.wrap(x * mainHorizontalScale * g),
                        PerlinNoise.wrap(y * mainVerticalScale * g),
                        PerlinNoise.wrap(z * mainHorizontalScale * g),
                        mainVerticalScale * g,
                        y * mainVerticalScale * g
                    )
                    / g;
            }

            g /= 2.0;
        }

        double h = (f / 10.0 + 1.0) / 2.0;
        boolean bl2 = h >= 1.0;
        boolean bl3 = h <= 0.0;
        g = 1.0;

        for (int j = 0; j < 16; j++) {
            double k = PerlinNoise.wrap(x * limitHorizontalScale * g);
            double l = PerlinNoise.wrap(y * limitVerticalScale * g);
            double m = PerlinNoise.wrap(z * limitHorizontalScale * g);
            double n = limitVerticalScale * g;
            if (!bl2) {
                ImprovedNoise improvedNoise2 = this.minLimitNoise.getOctaveNoise(j);
                if (improvedNoise2 != null) {
                    d += improvedNoise2.noise(k, l, m, n, y * n) / g;
                }
            }

            if (!bl3) {
                ImprovedNoise improvedNoise3 = this.maxLimitNoise.getOctaveNoise(j);
                if (improvedNoise3 != null) {
                    e += improvedNoise3.noise(k, l, m, n, y * n) / g;
                }
            }

            g /= 2.0;
        }

        return Mth.clampedLerp(d / 512.0, e / 512.0, h);
    }
}

