package net.minecraft.world.level.levelgen;

import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.TheEndBiomeSource;
import net.minecraft.world.level.levelgen.synth.BlendedNoise;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

public class NoiseSampler {
    private static final int OLD_CELL_COUNT_Y = 32;
    private static final float[] BIOME_WEIGHTS = Util.make(new float[25], fs -> {
        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                float f = 10.0F / Mth.sqrt(i * i + j * j + 0.2F);
                fs[i + 2 + (j + 2) * 5] = f;
            }
        }
    });
    private final BiomeSource biomeSource;
    private final int cellWidth;
    private final int cellHeight;
    private final int cellCountY;
    private final NoiseSettings noiseSettings;
    private final BlendedNoise blendedNoise;
    @Nullable
    private final SimplexNoise islandNoise;
    private final PerlinNoise depthNoise;
    private final double topSlideTarget;
    private final double topSlideSize;
    private final double topSlideOffset;
    private final double bottomSlideTarget;
    private final double bottomSlideSize;
    private final double bottomSlideOffset;
    private final double dimensionDensityFactor;
    private final double dimensionDensityOffset;
    @Nullable
    private final Cavifier cavifier;

    public NoiseSampler(
        BiomeSource biomeSource,
        int i,
        int j,
        int k,
        NoiseSettings noiseSettings,
        BlendedNoise blendedNoise,
        @Nullable SimplexNoise simplexNoise,
        PerlinNoise perlinNoise,
        @Nullable Cavifier cavifier
    ) {
        this.cellWidth = i;
        this.cellHeight = j;
        this.biomeSource = biomeSource;
        this.cellCountY = k;
        this.noiseSettings = noiseSettings;
        this.blendedNoise = blendedNoise;
        this.islandNoise = simplexNoise;
        this.depthNoise = perlinNoise;
        this.topSlideTarget = noiseSettings.topSlideSettings().target();
        this.topSlideSize = noiseSettings.topSlideSettings().size();
        this.topSlideOffset = noiseSettings.topSlideSettings().offset();
        this.bottomSlideTarget = noiseSettings.bottomSlideSettings().target();
        this.bottomSlideSize = noiseSettings.bottomSlideSettings().size();
        this.bottomSlideOffset = noiseSettings.bottomSlideSettings().offset();
        this.dimensionDensityFactor = noiseSettings.densityFactor();
        this.dimensionDensityOffset = noiseSettings.densityOffset();
        this.cavifier = cavifier;
    }

    public void fillNoiseColumn(double[] ds, int i, int j, NoiseSettings noiseSettings, int k, int l, int m) {
        double d;
        double e;
        if (this.islandNoise != null) {
            d = TheEndBiomeSource.getHeightValue(this.islandNoise, i, j) - 8.0F;
            if (d > 0.0) {
                e = 0.25;
            } else {
                e = 1.0;
            }
        } else {
            float g = 0.0F;
            float h = 0.0F;
            float n = 0.0F;
            int o = 2;
            int p = k;
            float q = this.biomeSource.getNoiseBiome(i, p, j).getDepth();

            for (int r = -2; r <= 2; r++) {
                for (int s = -2; s <= 2; s++) {
                    Biome biome = this.biomeSource.getNoiseBiome(i + r, p, j + s);
                    float t = biome.getDepth();
                    float u = biome.getScale();
                    float v;
                    float w;
                    if (noiseSettings.isAmplified() && t > 0.0F) {
                        v = 1.0F + t * 2.0F;
                        w = 1.0F + u * 4.0F;
                    } else {
                        v = t;
                        w = u;
                    }

                    float z = t > q ? 0.5F : 1.0F;
                    float ab = z * BIOME_WEIGHTS[r + 2 + (s + 2) * 5] / (v + 2.0F);
                    g += w * ab;
                    h += v * ab;
                    n += ab;
                }
            }

            float bb = h / n;
            float cb = g / n;
            double db = bb * 0.5F - 0.125F;
            double eb = cb * 0.9F + 0.1F;
            d = db * 0.265625;
            e = 96.0 / eb;
        }

        double hb = 684.412 * noiseSettings.noiseSamplingSettings().xzScale();
        double ib = 684.412 * noiseSettings.noiseSamplingSettings().yScale();
        double jb = hb / noiseSettings.noiseSamplingSettings().xzFactor();
        double kb = ib / noiseSettings.noiseSamplingSettings().yFactor();
        double lb = noiseSettings.randomDensityOffset() ? this.getRandomDensity(i, j) : 0.0;

        for (int mb = 0; mb <= m; mb++) {
            int nb = mb + l;
            double ob = this.blendedNoise.sampleAndClampNoise(i, nb, j, hb, ib, jb, kb);
            double pb = this.computeInitialDensity(nb, d, e, lb) + ob;
            pb = this.cavify(i * this.cellWidth, nb * this.cellHeight, j * this.cellWidth, pb);
            pb = this.applySlide(pb, nb);
            ds[mb] = pb;
        }
    }

    private double cavify(int i, int j, int k, double d) {
        return this.cavifier != null ? this.cavifier.cavify(i, j, k, d) : d;
    }

    private double computeInitialDensity(int i, double d, double e, double f) {
        double g = 1.0 - i * 2.0 / 32.0 + f;
        double h = g * this.dimensionDensityFactor + this.dimensionDensityOffset;
        double j = (h + d) * e;
        return j * (j > 0.0 ? 4 : 1);
    }

    private double applySlide(double d, int i) {
        int j = Mth.intFloorDiv(this.noiseSettings.minY(), this.cellHeight);
        int k = i - j;
        if (this.topSlideSize > 0.0) {
            double e = (this.cellCountY - k - this.topSlideOffset) / this.topSlideSize;
            d = Mth.clampedLerp(this.topSlideTarget, d, e);
        }

        if (this.bottomSlideSize > 0.0) {
            double f = (k - this.bottomSlideOffset) / this.bottomSlideSize;
            d = Mth.clampedLerp(this.bottomSlideTarget, d, f);
        }

        return d;
    }

    private double getRandomDensity(int i, int j) {
        double d = this.depthNoise.getValue(i * 200, 10.0, j * 200, 1.0, 0.0, true);
        double e;
        if (d < 0.0) {
            e = -d * 0.3;
        } else {
            e = d;
        }

        double g = e * 24.575625 - 2.0;
        return g < 0.0 ? g * 0.009486607142857142 : Math.min(g, 1.0) * 0.006640625;
    }
}

