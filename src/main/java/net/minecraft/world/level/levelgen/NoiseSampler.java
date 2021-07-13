package net.minecraft.world.level.levelgen;

import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.TheEndBiomeSource;
import net.minecraft.world.level.levelgen.synth.BlendedNoise;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

public class NoiseSampler {
    private static final int OLD_CELL_COUNT_Y = 32;
    private static final float[] BIOME_WEIGHTS = (float[])Util.make(new float[25], (fs) -> {
        for(int i = -2; i <= 2; ++i) {
            for(int j = -2; j <= 2; ++j) {
                float f = 10.0F / Mth.sqrt((float)(i * i + j * j) + 0.2F);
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
    private final NoiseModifier caveNoiseModifier;

    public NoiseSampler(BiomeSource biomeSource, int i, int j, int k, NoiseSettings noiseSettings, BlendedNoise blendedNoise, @Nullable SimplexNoise simplexNoise, PerlinNoise perlinNoise, NoiseModifier noiseModifier) {
        this.cellWidth = i;
        this.cellHeight = j;
        this.biomeSource = biomeSource;
        this.cellCountY = k;
        this.noiseSettings = noiseSettings;
        this.blendedNoise = blendedNoise;
        this.islandNoise = simplexNoise;
        this.depthNoise = perlinNoise;
        this.topSlideTarget = (double)noiseSettings.topSlideSettings().target();
        this.topSlideSize = (double)noiseSettings.topSlideSettings().size();
        this.topSlideOffset = (double)noiseSettings.topSlideSettings().offset();
        this.bottomSlideTarget = (double)noiseSettings.bottomSlideSettings().target();
        this.bottomSlideSize = (double)noiseSettings.bottomSlideSettings().size();
        this.bottomSlideOffset = (double)noiseSettings.bottomSlideSettings().offset();
        this.dimensionDensityFactor = noiseSettings.densityFactor();
        this.dimensionDensityOffset = noiseSettings.densityOffset();
        this.caveNoiseModifier = noiseModifier;
    }

    public void fillNoiseColumn(double[] ds, int i, int j, NoiseSettings noiseSettings, int k, int l, int m) {
        double g;
        double h;
        if (this.islandNoise != null) {
            g = (double)(TheEndBiomeSource.getHeightValue(this.islandNoise, i, j) - 8.0F);
            if (g > 0.0) {
                h = 0.25;
            } else {
                h = 1.0;
            }
        } else {
            int n = i * this.cellWidth >> 2;
            int o = j * this.cellWidth >> 2;
            double[] es = this.biomeSource.getOffsetAndFactor(n, o);
            g = es[0];
            h = es[1];
        }

        double p = 684.412 * noiseSettings.noiseSamplingSettings().xzScale();
        double q = 684.412 * noiseSettings.noiseSamplingSettings().yScale();
        double r = p / noiseSettings.noiseSamplingSettings().xzFactor();
        double s = q / noiseSettings.noiseSamplingSettings().yFactor();

        for(int t = 0; t <= m; ++t) {
            int u = t + l;
            double v = (double)(u * this.cellHeight);
            double w = this.blendedNoise.sampleAndClampNoise(i, u, j, p, q, r, s);
            double x = this.computeInitialDensity(v, g, h, 0.0) + w;
            x = this.caveNoiseModifier.modifyNoise(x, i * this.cellWidth, u * this.cellHeight, j * this.cellWidth);
            x = this.applySlide(x, u);
            ds[t] = x;
        }

    }

    private double computeInitialDensity(double d, double e, double f, double g) {
        double h = computeDimensionDensity(this.dimensionDensityFactor, this.dimensionDensityOffset, d, g);
        double i = (h + e) * f;
        return i * (double)(i > 0.0 ? 4 : 1);
    }

    public static double computeDimensionDensity(double d, double e, double f) {
        return computeDimensionDensity(d, e, f, 0.0);
    }

    public static double computeDimensionDensity(double d, double e, double f, double g) {
        double h = 1.0 - f / 128.0 + g;
        return h * d + e;
    }

    private double applySlide(double d, int i) {
        int j = Mth.intFloorDiv(this.noiseSettings.minY(), this.cellHeight);
        int k = i - j;
        double f;
        if (this.topSlideSize > 0.0) {
            f = ((double)(this.cellCountY - k) - this.topSlideOffset) / this.topSlideSize;
            d = Mth.clampedLerp(this.topSlideTarget, d, f);
        }

        if (this.bottomSlideSize > 0.0) {
            f = ((double)k - this.bottomSlideOffset) / this.bottomSlideSize;
            d = Mth.clampedLerp(this.bottomSlideTarget, d, f);
        }

        return d;
    }

    private double getRandomDensity(int i, int j) {
        double d = this.depthNoise.getValue((double)(i * 200), 10.0, (double)(j * 200), 1.0, 0.0, true);
        double f;
        if (d < 0.0) {
            f = -d * 0.3;
        } else {
            f = d;
        }

        double g = f * 24.575625 - 2.0;
        return g < 0.0 ? g * 0.009486607142857142 : Math.min(g, 1.0) * 0.006640625;
    }

    protected int getPreliminarySurfaceLevel(int i, int j, int k) {
        int l = Math.floorDiv(i, this.cellWidth);
        int m = Math.floorDiv(k, this.cellWidth);
        int n = Mth.intFloorDiv(this.noiseSettings.minY(), this.cellHeight);
        int o = Mth.intFloorDiv(this.noiseSettings.height(), this.cellHeight);
        int p = true;
        int q = true;
        int r = Integer.MAX_VALUE;

        for(int s = l - 2; s <= l + 2; s += 2) {
            for(int t = m - 2; t <= m + 2; t += 2) {
                int u = s * this.cellWidth >> 2;
                int v = t * this.cellWidth >> 2;
                double[] ds = this.biomeSource.getOffsetAndFactor(u, v);
                double d = ds[0];
                double e = ds[1];

                for(int w = n; w <= n + o; ++w) {
                    int x = w - n;
                    double f = (double)(w * this.cellHeight);
                    double g = -90.0;
                    double h = this.computeInitialDensity(f, d, e, 0.0) + -90.0;
                    double y = this.applySlide(h, x);
                    if (this.isAbovePreliminarySurfaceLevel(y)) {
                        r = Math.min(w * this.cellHeight, r);
                        break;
                    }
                }
            }
        }

        return r;
    }

    private boolean isAbovePreliminarySurfaceLevel(double d) {
        return d < 50.0;
    }
}

