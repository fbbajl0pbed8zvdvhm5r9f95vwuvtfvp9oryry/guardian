package net.minecraft.world.level.levelgen;

import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.TheEndBiomeSource;
import net.minecraft.world.level.levelgen.synth.BlendedNoise;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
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
    private final NormalNoise mountainPeakNoise;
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
        this.mountainPeakNoise = NormalNoise.create(new WorldgenRandom(42L), -16, (double[])(1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0));
    }

    public void fillNoiseColumn(double[] ds, int i, int j, NoiseSettings noiseSettings, int k, int l, int m) {
        double h;
        double p;
        double q;
        if (this.islandNoise != null) {
            h = (double)(TheEndBiomeSource.getHeightValue(this.islandNoise, i, j) - 8.0F);
            q = 0.0;
            if (h > 0.0) {
                p = 0.25;
            } else {
                p = 1.0;
            }
        } else {
            int n = i * this.cellWidth >> 2;
            int o = j * this.cellWidth >> 2;
            BiomeSource.TerrainShape terrainShape = this.biomeSource.getTerrainShape(n, o);
            h = terrainShape.offset;
            p = terrainShape.factor;
            q = (double)terrainShape.peaks;
        }

        double r = 684.412 * noiseSettings.noiseSamplingSettings().xzScale();
        double s = 684.412 * noiseSettings.noiseSamplingSettings().yScale();
        double t = r / noiseSettings.noiseSamplingSettings().xzFactor();
        double u = s / noiseSettings.noiseSamplingSettings().yFactor();

        for(int v = 0; v <= m; ++v) {
            int w = v + l;
            double x = (double)(i * this.cellHeight);
            double y = (double)(w * this.cellHeight);
            double z = (double)(j * this.cellHeight);
            double ab = this.blendedNoise.sampleAndClampNoise(i, w, j, r, s, t, u);
            double bb = this.samplePeakNoise(q, x, z);
            double cb = bb / 128.0;
            double db = this.computeInitialDensity(y, h, p, 0.0, cb) + ab;
            db = this.caveNoiseModifier.modifyNoise(db, i * this.cellWidth, w * this.cellHeight, j * this.cellWidth);
            db = this.applySlide(db, w);
            ds[v] = db;
        }

    }

    private double samplePeakNoise(double d, double e, double f) {
        if (d == 0.0) {
            return 0.0;
        } else {
            float g = 3000.0F / (float)this.cellWidth;
            double h = this.mountainPeakNoise.getValue(e * (double)g, 0.0, f * (double)g);
            return h > 0.0 ? d * h : d / 2.0 * h;
        }
    }

    private double computeInitialDensity(double d, double e, double f, double g, double h) {
        double i = computeDimensionDensity(this.dimensionDensityFactor, this.dimensionDensityOffset, d, g);
        double j = (i + e + h) * f;
        return j * (double)(j > 0.0 ? 4 : 1);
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

    protected SurfaceInfo getSurfaceInfo(int i, int j) {
        int k = Math.floorDiv(i, this.cellWidth);
        int l = Math.floorDiv(j, this.cellWidth);
        int m = Mth.intFloorDiv(this.noiseSettings.minY(), this.cellHeight);
        int n = Mth.intFloorDiv(this.noiseSettings.height(), this.cellHeight);
        int o = true;
        int p = true;
        boolean bl = false;
        int q = Integer.MAX_VALUE;

        for(int r = k - 2; r <= k + 2; r += 2) {
            for(int s = l - 2; s <= l + 2; s += 2) {
                int t = r * this.cellWidth >> 2;
                int u = s * this.cellWidth >> 2;
                BiomeSource.TerrainShape terrainShape = this.biomeSource.getTerrainShape(t, u);
                double d = terrainShape.offset;
                double e = terrainShape.factor;
                if (terrainShape.nearWater) {
                    bl = true;
                }

                for(int v = m; v <= m + n; ++v) {
                    int w = v - m;
                    double f = (double)(v * this.cellHeight);
                    double g = -70.0;
                    double h = 0.0;
                    double x = this.computeInitialDensity(f, d, e, 0.0, 0.0) + -70.0;
                    double y = this.applySlide(x, w);
                    if (this.isAbovePreliminarySurfaceLevel(y)) {
                        q = Math.min(v * this.cellHeight, q);
                        break;
                    }
                }
            }
        }

        return new SurfaceInfo(q, bl);
    }

    protected int getPreliminarySurfaceLevel(int i, int j) {
        return this.getSurfaceInfo(i, j).preliminarySurfaceLevel;
    }

    private boolean isAbovePreliminarySurfaceLevel(double d) {
        return d < 50.0;
    }

    public static class SurfaceInfo {
        public final int preliminarySurfaceLevel;
        public final boolean nearWater;

        SurfaceInfo(int i, boolean bl) {
            this.preliminarySurfaceLevel = i;
            this.nearWater = bl;
        }
    }
}

