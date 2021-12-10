package net.minecraft.world.level.levelgen.synth;

import com.google.common.annotations.VisibleForTesting;
import java.util.stream.IntStream;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.NoiseSamplingSettings;
import net.minecraft.world.level.levelgen.RandomSource;

/**
 * This class wraps three individual perlin noise octaves samplers.
 * It computes the octaves of the main noise, and then uses that as a linear interpolation value between the minimum and maximum limit noises.
 */
public class BlendedNoise implements NoiseChunk.NoiseFiller {
    private final PerlinNoise minLimitNoise;
    private final PerlinNoise maxLimitNoise;
    private final PerlinNoise mainNoise;
    private final double xzScale;
    private final double yScale;
    private final double xzMainScale;
    private final double yMainScale;
    private final int cellWidth;
    private final int cellHeight;

    private BlendedNoise(
        PerlinNoise minLimitNoise, PerlinNoise maxLimitNoise, PerlinNoise mainNoise, NoiseSamplingSettings noiseSamplingSettings, int cellWidth, int cellHeight
    ) {
        this.minLimitNoise = minLimitNoise;
        this.maxLimitNoise = maxLimitNoise;
        this.mainNoise = mainNoise;
        this.xzScale = 684.412 * noiseSamplingSettings.xzScale();
        this.yScale = 684.412 * noiseSamplingSettings.yScale();
        this.xzMainScale = this.xzScale / noiseSamplingSettings.xzFactor();
        this.yMainScale = this.yScale / noiseSamplingSettings.yFactor();
        this.cellWidth = cellWidth;
        this.cellHeight = cellHeight;
    }

    public BlendedNoise(RandomSource randomSource, NoiseSamplingSettings noiseSamplingSettings, int i, int j) {
        this(
            PerlinNoise.createLegacyForBlendedNoise(randomSource, IntStream.rangeClosed(-15, 0)),
            PerlinNoise.createLegacyForBlendedNoise(randomSource, IntStream.rangeClosed(-15, 0)),
            PerlinNoise.createLegacyForBlendedNoise(randomSource, IntStream.rangeClosed(-7, 0)),
            noiseSamplingSettings,
            i,
            j
        );
    }

    @Override
    public double calculateNoise(int i, int j, int k) {
        int l = Math.floorDiv(i, this.cellWidth);
        int m = Math.floorDiv(j, this.cellHeight);
        int n = Math.floorDiv(k, this.cellWidth);
        double d = 0.0;
        double e = 0.0;
        double f = 0.0;
        boolean bl = true;
        double g = 1.0;

        for (int o = 0; o < 8; o++) {
            ImprovedNoise improvedNoise = this.mainNoise.getOctaveNoise(o);
            if (improvedNoise != null) {
                f += improvedNoise.noise(
                        PerlinNoise.wrap(l * this.xzMainScale * g),
                        PerlinNoise.wrap(m * this.yMainScale * g),
                        PerlinNoise.wrap(n * this.xzMainScale * g),
                        this.yMainScale * g,
                        m * this.yMainScale * g
                    )
                    / g;
            }

            g /= 2.0;
        }

        double h = (f / 10.0 + 1.0) / 2.0;
        boolean bl2 = h >= 1.0;
        boolean bl3 = h <= 0.0;
        g = 1.0;

        for (int p = 0; p < 16; p++) {
            double q = PerlinNoise.wrap(l * this.xzScale * g);
            double r = PerlinNoise.wrap(m * this.yScale * g);
            double s = PerlinNoise.wrap(n * this.xzScale * g);
            double t = this.yScale * g;
            if (!bl2) {
                ImprovedNoise improvedNoise2 = this.minLimitNoise.getOctaveNoise(p);
                if (improvedNoise2 != null) {
                    d += improvedNoise2.noise(q, r, s, t, m * t) / g;
                }
            }

            if (!bl3) {
                ImprovedNoise improvedNoise3 = this.maxLimitNoise.getOctaveNoise(p);
                if (improvedNoise3 != null) {
                    e += improvedNoise3.noise(q, r, s, t, m * t) / g;
                }
            }

            g /= 2.0;
        }

        return Mth.clampedLerp(d / 512.0, e / 512.0, h) / 128.0;
    }

    @VisibleForTesting
    public void parityConfigString(StringBuilder stringBuilder) {
        stringBuilder.append("BlendedNoise{minLimitNoise=");
        this.minLimitNoise.parityConfigString(stringBuilder);
        stringBuilder.append(", maxLimitNoise=");
        this.maxLimitNoise.parityConfigString(stringBuilder);
        stringBuilder.append(", mainNoise=");
        this.mainNoise.parityConfigString(stringBuilder);
        stringBuilder.append(
                String.format(
                    ", xzScale=%.3f, yScale=%.3f, xzMainScale=%.3f, yMainScale=%.3f, cellWidth=%d, cellHeight=%d",
                    this.xzScale,
                    this.yScale,
                    this.xzMainScale,
                    this.yMainScale,
                    this.cellWidth,
                    this.cellHeight
                )
            )
            .append('}');
    }
}

