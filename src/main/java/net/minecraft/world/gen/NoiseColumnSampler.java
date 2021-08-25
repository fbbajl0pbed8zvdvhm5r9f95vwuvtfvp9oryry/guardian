package net.minecraft.world.gen;

import javax.annotation.Nullable;
import net.minecraft.class_5818$class_6483;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.noise.DoublePerlinNoiseSampler;
import net.minecraft.util.math.noise.InterpolatedNoiseSampler;
import net.minecraft.util.math.noise.OctavePerlinNoiseSampler;
import net.minecraft.util.math.noise.SimplexNoiseSampler;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.biome.source.TheEndBiomeSource;
import net.minecraft.world.gen.chunk.GenerationShapeConfig;
import net.minecraft.world.gen.chunk.WeightSampler;

/**
 * Samples noise values for use in chunk generation.
 */
public class NoiseColumnSampler {
    private static final int field_31470 = 32;
    /**
     * Table of weights used to weight faraway biomes less than nearby biomes.
     */
    private static final float[] BIOME_WEIGHT_TABLE = Util.make(new float[25], array -> {
        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                float f = 10.0F / MathHelper.sqrt(i * i + j * j + 0.2F);
                array[i + 2 + (j + 2) * 5] = f;
            }
        }
    });
    private final BiomeSource biomeSource;
    private final int horizontalNoiseResolution;
    private final int verticalNoiseResolution;
    private final int noiseSizeY;
    private final GenerationShapeConfig config;
    private final InterpolatedNoiseSampler noise;
    @Nullable
    private final SimplexNoiseSampler islandNoise;
    private final OctavePerlinNoiseSampler densityNoise;
    private final DoublePerlinNoiseSampler field_34344;
    private final double topSlideTarget;
    private final double topSlideSize;
    private final double topSlideOffset;
    private final double bottomSlideTarget;
    private final double bottomSlideSize;
    private final double bottomSlideOffset;
    private final double densityFactor;
    private final double densityOffset;
    private final WeightSampler weightSampler;

    public NoiseColumnSampler(
        BiomeSource biomeSource,
        int horizontalNoiseResolution,
        int verticalNoiseResolution,
        int noiseSizeY,
        GenerationShapeConfig config,
        InterpolatedNoiseSampler noise,
        @Nullable SimplexNoiseSampler islandNoise,
        OctavePerlinNoiseSampler densityNoise,
        WeightSampler weightSampler
    ) {
        this.horizontalNoiseResolution = horizontalNoiseResolution;
        this.verticalNoiseResolution = verticalNoiseResolution;
        this.biomeSource = biomeSource;
        this.noiseSizeY = noiseSizeY;
        this.config = config;
        this.noise = noise;
        this.islandNoise = islandNoise;
        this.densityNoise = densityNoise;
        this.topSlideTarget = config.getTopSlide().getTarget();
        this.topSlideSize = config.getTopSlide().getSize();
        this.topSlideOffset = config.getTopSlide().getOffset();
        this.bottomSlideTarget = config.getBottomSlide().getTarget();
        this.bottomSlideSize = config.getBottomSlide().getSize();
        this.bottomSlideOffset = config.getBottomSlide().getOffset();
        this.densityFactor = config.getDensityFactor();
        this.densityOffset = config.getDensityOffset();
        this.weightSampler = weightSampler;
        this.field_34344 = DoublePerlinNoiseSampler.create(
            new ChunkRandom(42L), -16, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0
        );
    }

    /**
     * Samples the noise for the given column and stores it in the buffer parameter.
     */
    public void sampleNoiseColumn(double[] buffer, int x, int z, GenerationShapeConfig config, int seaLevel, int minY, int noiseSizeY) {
        double d;
        double f;
        double e;
        if (this.islandNoise != null) {
            d = TheEndBiomeSource.getNoiseAt(this.islandNoise, x, z) - 8.0F;
            e = 0.0;
            if (d > 0.0) {
                f = 0.25;
            } else {
                f = 1.0;
            }
        } else {
            int i = x * this.horizontalNoiseResolution >> 2;
            int j = z * this.horizontalNoiseResolution >> 2;
            BiomeSource.TerrainParameters terrainParameters = this.biomeSource.getTerrainParameters(i, j);
            d = terrainParameters.offset;
            f = terrainParameters.factor;
            e = terrainParameters.field_34341;
        }

        double m = 684.412 * config.getSampling().getXZScale();
        double n = 684.412 * config.getSampling().getYScale();
        double o = m / config.getSampling().getXZFactor();
        double p = n / config.getSampling().getYFactor();

        for (int q = 0; q <= noiseSizeY; q++) {
            int r = q + minY;
            double s = x * this.verticalNoiseResolution;
            double t = r * this.verticalNoiseResolution;
            double u = z * this.verticalNoiseResolution;
            double v = this.noise.sample(x, r, z, m, n, o, p);
            double w = this.method_37873(e, s, u);
            double y = w / 128.0;
            double ab = this.getOffset(t, d, f, 0.0, y) + v;
            ab = this.weightSampler.sample(ab, x * this.horizontalNoiseResolution, r * this.verticalNoiseResolution, z * this.horizontalNoiseResolution);
            ab = this.applySlides(ab, r);
            buffer[q] = ab;
        }
    }

    private double method_37873(double d, double e, double f) {
        if (d == 0.0) {
            return 0.0;
        }

        float g = 3000.0F / this.horizontalNoiseResolution;
        double h = this.field_34344.sample(e * g, 0.0, f * g);
        return h > 0.0 ? d * h : d / 2.0 * h;
    }

    /**
     * Calculates an offset for the noise.
     * <p>For example in the overworld, this makes lower y values solid while making higher y values air.
     */
    private double getOffset(double verticalNoiseResolution, double offset, double d, double e, double f) {
        double g = getDepth(this.densityFactor, this.densityOffset, verticalNoiseResolution, e);
        double h = (g + offset + f) * d;
        return h * (h > 0.0 ? 4 : 1);
    }

    public static double getDepth(double densityFactor, double densityOffset, double height) {
        return getDepth(densityFactor, densityOffset, height, 0.0);
    }

    public static double getDepth(double densityFactor, double densityOffset, double height, double offset) {
        double d = 1.0 - height / 128.0 + offset;
        return d * densityFactor + densityOffset;
    }

    /**
     * Interpolates the noise at the top and bottom of the world.
     */
    private double applySlides(double noise, int y) {
        int i = MathHelper.floorDiv(this.config.getMinimumY(), this.verticalNoiseResolution);
        int j = y - i;
        if (this.topSlideSize > 0.0) {
            double d = (this.noiseSizeY - j - this.topSlideOffset) / this.topSlideSize;
            noise = MathHelper.clampedLerp(this.topSlideTarget, noise, d);
        }

        if (this.bottomSlideSize > 0.0) {
            double e = (j - this.bottomSlideOffset) / this.bottomSlideSize;
            noise = MathHelper.clampedLerp(this.bottomSlideTarget, noise, e);
        }

        return noise;
    }

    /**
     * Applies a random change to the density to subtly vary the height of the terrain.
     */
    private double getDensityNoise(int x, int z) {
        double d = this.densityNoise.sample(x * 200, 10.0, z * 200, 1.0, 0.0, true);
        double e;
        if (d < 0.0) {
            e = -d * 0.3;
        } else {
            e = d;
        }

        double g = e * 24.575625 - 2.0;
        return g < 0.0 ? g * 0.009486607142857142 : Math.min(g, 1.0) * 0.006640625;
    }

    protected class_5818$class_6483 method_37849(int i, int j) {
        int k = Math.floorDiv(i, this.horizontalNoiseResolution);
        int l = Math.floorDiv(j, this.horizontalNoiseResolution);
        int m = MathHelper.floorDiv(this.config.getMinimumY(), this.verticalNoiseResolution);
        int n = MathHelper.floorDiv(this.config.getHeight(), this.verticalNoiseResolution);
        int o = 2;
        int p = 1;
        boolean bl = false;
        int q = Integer.MAX_VALUE;

        for (int r = k - 2; r <= k + 2; r += 2) {
            for (int s = l - 2; s <= l + 2; s += 2) {
                int t = r * this.horizontalNoiseResolution >> 2;
                int u = s * this.horizontalNoiseResolution >> 2;
                BiomeSource.TerrainParameters terrainParameters = this.biomeSource.getTerrainParameters(t, u);
                double d = terrainParameters.offset;
                double e = terrainParameters.factor;
                if (terrainParameters.coast) {
                    bl = true;
                }

                for (int v = m; v <= m + n; v++) {
                    int w = v - m;
                    double f = v * this.verticalNoiseResolution;
                    double g = -70.0;
                    double h = 0.0;
                    double x = this.getOffset(f, d, e, 0.0, 0.0) + -70.0;
                    double y = this.applySlides(x, w);
                    if (this.method_37763(y)) {
                        q = Math.min(v * this.verticalNoiseResolution, q);
                        break;
                    }
                }
            }
        }

        return new class_5818$class_6483(q, bl);
    }

    protected int method_37766(int i, int j) {
        return this.method_37849(i, j).field_34307;
    }

    private boolean method_37763(double d) {
        return d < 50.0;
    }
}

