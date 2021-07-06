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

/**
 * Samples the base terrain density noise, using the biome's depth and scale factors.
 */
public class NoiseSampler {
    private static final int OLD_CELL_COUNT_Y = 32;
    private static final float[] BIOME_WEIGHTS = Util.make(new float[25], kernel -> {
        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                float f = 10.0F / Mth.sqrt(i * i + j * j + 0.2F);
                kernel[i + 2 + (j + 2) * 5] = f;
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

    public NoiseSampler(
        BiomeSource biomeSource,
        int cellWidth,
        int cellHeight,
        int cellCountY,
        NoiseSettings noiseSettings,
        BlendedNoise blendedNoise,
        @Nullable SimplexNoise islandNoise,
        PerlinNoise depthNoise,
        NoiseModifier caveNoiseModifier
    ) {
        this.cellWidth = cellWidth;
        this.cellHeight = cellHeight;
        this.biomeSource = biomeSource;
        this.cellCountY = cellCountY;
        this.noiseSettings = noiseSettings;
        this.blendedNoise = blendedNoise;
        this.islandNoise = islandNoise;
        this.depthNoise = depthNoise;
        this.topSlideTarget = noiseSettings.topSlideSettings().target();
        this.topSlideSize = noiseSettings.topSlideSettings().size();
        this.topSlideOffset = noiseSettings.topSlideSettings().offset();
        this.bottomSlideTarget = noiseSettings.bottomSlideSettings().target();
        this.bottomSlideSize = noiseSettings.bottomSlideSettings().size();
        this.bottomSlideOffset = noiseSettings.bottomSlideSettings().offset();
        this.dimensionDensityFactor = noiseSettings.densityFactor();
        this.dimensionDensityOffset = noiseSettings.densityOffset();
        this.caveNoiseModifier = caveNoiseModifier;
    }

    public void fillNoiseColumn(double[] noiseValues, int cellX, int cellZ, NoiseSettings noiseSettings, int biomeY, int minCellY, int cellCountY) {
        double d;
        double e;
        if (this.islandNoise != null) {
            d = TheEndBiomeSource.getHeightValue(this.islandNoise, cellX, cellZ) - 8.0F;
            if (d > 0.0) {
                e = 0.25;
            } else {
                e = 1.0;
            }
        } else {
            float g = 0.0F;
            float h = 0.0F;
            float i = 0.0F;
            int j = 2;
            int k = biomeY;
            float l = this.biomeSource.getNoiseBiome(cellX, k, cellZ).getDepth();

            for (int m = -2; m <= 2; m++) {
                for (int n = -2; n <= 2; n++) {
                    Biome biome = this.biomeSource.getNoiseBiome(cellX + m, k, cellZ + n);
                    float o = biome.getDepth();
                    float p = biome.getScale();
                    float q;
                    float r;
                    if (noiseSettings.isAmplified() && o > 0.0F) {
                        q = 1.0F + o * 2.0F;
                        r = 1.0F + p * 4.0F;
                    } else {
                        q = o;
                        r = p;
                    }

                    float u = o > l ? 0.5F : 1.0F;
                    float v = u * BIOME_WEIGHTS[m + 2 + (n + 2) * 5] / (q + 2.0F);
                    g += r * v;
                    h += q * v;
                    i += v;
                }
            }

            float w = h / i;
            float x = g / i;
            double y = w * 0.5F - 0.125F;
            double z = x * 0.9F + 0.1F;
            d = y * 0.265625;
            e = 96.0 / z;
        }

        double cb = 684.412 * noiseSettings.noiseSamplingSettings().xzScale();
        double db = 684.412 * noiseSettings.noiseSamplingSettings().yScale();
        double eb = cb / noiseSettings.noiseSamplingSettings().xzFactor();
        double fb = db / noiseSettings.noiseSamplingSettings().yFactor();
        double gb = noiseSettings.randomDensityOffset() ? this.getRandomDensity(cellX, cellZ) : 0.0;

        for (int hb = 0; hb <= cellCountY; hb++) {
            int ib = hb + minCellY;
            double jb = this.blendedNoise.sampleAndClampNoise(cellX, ib, cellZ, cb, db, eb, fb);
            double kb = this.computeInitialDensity(ib, d, e, gb) + jb;
            kb = this.caveNoiseModifier.modifyNoise(kb, ib * this.cellHeight, cellZ * this.cellWidth, cellX * this.cellWidth);
            kb = this.applySlide(kb, ib);
            noiseValues[hb] = kb;
        }
    }

    /**
     * Computes an initial density for the noise, which controls the overall style of the terrain.
     * For example, in the overworld, this density is inversely proportional to the y value, and results in terrain that is solid at the bottom and air at the top.
     */
    private double computeInitialDensity(int y, double depth, double scale, double randomDensityOffset) {
        double d = 1.0 - y * 2.0 / 32.0 + randomDensityOffset;
        double e = d * this.dimensionDensityFactor + this.dimensionDensityOffset;
        double f = (e + depth) * scale;
        return f * (f > 0.0 ? 4 : 1);
    }

    /**
     * Applies a slide factor to the density noise, which interpolates the edges of the world towards a target value.
     */
    private double applySlide(double noise, int y) {
        int i = Mth.intFloorDiv(this.noiseSettings.minY(), this.cellHeight);
        int j = y - i;
        if (this.topSlideSize > 0.0) {
            double d = (this.cellCountY - j - this.topSlideOffset) / this.topSlideSize;
            noise = Mth.clampedLerp(this.topSlideTarget, noise, d);
        }

        if (this.bottomSlideSize > 0.0) {
            double e = (j - this.bottomSlideOffset) / this.bottomSlideSize;
            noise = Mth.clampedLerp(this.bottomSlideTarget, noise, e);
        }

        return noise;
    }

    private double getRandomDensity(int x, int z) {
        double d = this.depthNoise.getValue(x * 200, 10.0, z * 200, 1.0, 0.0, true);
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

