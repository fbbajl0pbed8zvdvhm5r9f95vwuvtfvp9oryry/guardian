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

    public NoiseSampler(
        BiomeSource biomeSource,
        int i,
        int j,
        int k,
        NoiseSettings noiseSettings,
        BlendedNoise blendedNoise,
        @Nullable SimplexNoise simplexNoise,
        PerlinNoise perlinNoise,
        NoiseModifier noiseModifier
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
        this.caveNoiseModifier = noiseModifier;
        this.mountainPeakNoise = NormalNoise.create(
            new WorldgenRandom(42L), -16, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0
        );
    }

    public void fillNoiseColumn(double[] ds, int i, int j, NoiseSettings noiseSettings, int k, int l, int m) {
        double d;
        double f;
        double e;
        if (this.islandNoise != null) {
            d = TheEndBiomeSource.getHeightValue(this.islandNoise, i, j) - 8.0F;
            e = 0.0;
            if (d > 0.0) {
                f = 0.25;
            } else {
                f = 1.0;
            }
        } else {
            int n = i * this.cellWidth >> 2;
            int o = j * this.cellWidth >> 2;
            BiomeSource.TerrainShape terrainShape = this.biomeSource.getTerrainShape(n, o);
            d = terrainShape.offset;
            f = terrainShape.factor;
            e = terrainShape.peaks;
        }

        double r = 684.412 * noiseSettings.noiseSamplingSettings().xzScale();
        double s = 684.412 * noiseSettings.noiseSamplingSettings().yScale();
        double t = r / noiseSettings.noiseSamplingSettings().xzFactor();
        double u = s / noiseSettings.noiseSamplingSettings().yFactor();

        for (int v = 0; v <= m; v++) {
            int w = v + l;
            double x = i * this.cellHeight;
            double y = w * this.cellHeight;
            double z = j * this.cellHeight;
            double ab = this.blendedNoise.sampleAndClampNoise(i, w, j, r, s, t, u);
            double bb = this.samplePeakNoise(e, x, z);
            double cb = bb / 128.0;
            double db = this.computeInitialDensity(y, d, f, 0.0, cb) + ab;
            db = this.caveNoiseModifier.modifyNoise(db, i * this.cellWidth, w * this.cellHeight, j * this.cellWidth);
            db = this.applySlide(db, w);
            ds[v] = db;
        }
    }

    private double samplePeakNoise(double d, double e, double f) {
        if (d == 0.0) {
            return 0.0;
        }

        float g = 3000.0F / this.cellWidth;
        double h = this.mountainPeakNoise.getValue(e * g, 0.0, f * g);
        return h > 0.0 ? d * h : d / 2.0 * h;
    }

    private double computeInitialDensity(double d, double e, double f, double g, double h) {
        double i = computeDimensionDensity(this.dimensionDensityFactor, this.dimensionDensityOffset, d, g);
        double j = (i + e + h) * f;
        return j * (j > 0.0 ? 4 : 1);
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

    protected NoiseSampler.SurfaceInfo getSurfaceInfo(int i, int j) {
        int k = Math.floorDiv(i, this.cellWidth);
        int l = Math.floorDiv(j, this.cellWidth);
        int m = Mth.intFloorDiv(this.noiseSettings.minY(), this.cellHeight);
        int n = Mth.intFloorDiv(this.noiseSettings.height(), this.cellHeight);
        int o = 2;
        int p = 1;
        boolean bl = false;
        int q = Integer.MAX_VALUE;

        for (int r = k - 2; r <= k + 2; r += 2) {
            for (int s = l - 2; s <= l + 2; s += 2) {
                int t = r * this.cellWidth >> 2;
                int u = s * this.cellWidth >> 2;
                BiomeSource.TerrainShape terrainShape = this.biomeSource.getTerrainShape(t, u);
                double d = terrainShape.offset;
                double e = terrainShape.factor;
                if (terrainShape.nearWater) {
                    bl = true;
                }

                for (int v = m; v <= m + n; v++) {
                    int w = v - m;
                    double f = v * this.cellHeight;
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

        return new NoiseSampler.SurfaceInfo(q, bl);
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

