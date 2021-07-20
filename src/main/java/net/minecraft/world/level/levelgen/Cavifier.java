package net.minecraft.world.level.levelgen;

import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.synth.NoiseUtils;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public class Cavifier implements NoiseModifier {
    private final int minCellY;
    private final NormalNoise layerNoiseSource;
    private final NormalNoise pillarNoiseSource;
    private final NormalNoise pillarRarenessModulator;
    private final NormalNoise pillarThicknessModulator;
    private final NormalNoise spaghetti2dNoiseSource;
    private final NormalNoise spaghetti2dElevationModulator;
    private final NormalNoise spaghetti2dRarityModulator;
    private final NormalNoise spaghetti2dThicknessModulator;
    private final NormalNoise spaghetti3dNoiseSource1;
    private final NormalNoise spaghetti3dNoiseSource2;
    private final NormalNoise spaghetti3dRarityModulator;
    private final NormalNoise spaghetti3dThicknessModulator;
    private final NormalNoise spaghettiRoughnessNoise;
    private final NormalNoise spaghettiRoughnessModulator;
    private final NormalNoise bigEntranceNoiseSource;
    private final NormalNoise cheeseNoiseSource;
    private static final int CHEESE_NOISE_RANGE = 128;
    private static final int SURFACE_DENSITY_THRESHOLD = 200;

    public Cavifier(RandomSource randomSource, int i) {
        this.minCellY = i;
        this.pillarNoiseSource = NormalNoise.create(new SimpleRandomSource(randomSource.nextLong()), -7, 1.0, 1.0);
        this.pillarRarenessModulator = NormalNoise.create(new SimpleRandomSource(randomSource.nextLong()), -8, 1.0);
        this.pillarThicknessModulator = NormalNoise.create(new SimpleRandomSource(randomSource.nextLong()), -8, 1.0);
        this.spaghetti2dNoiseSource = NormalNoise.create(new SimpleRandomSource(randomSource.nextLong()), -7, 1.0);
        this.spaghetti2dElevationModulator = NormalNoise.create(new SimpleRandomSource(randomSource.nextLong()), -8, 1.0);
        this.spaghetti2dRarityModulator = NormalNoise.create(new SimpleRandomSource(randomSource.nextLong()), -11, 1.0);
        this.spaghetti2dThicknessModulator = NormalNoise.create(new SimpleRandomSource(randomSource.nextLong()), -11, 1.0);
        this.spaghetti3dNoiseSource1 = NormalNoise.create(new SimpleRandomSource(randomSource.nextLong()), -7, 1.0);
        this.spaghetti3dNoiseSource2 = NormalNoise.create(new SimpleRandomSource(randomSource.nextLong()), -7, 1.0);
        this.spaghetti3dRarityModulator = NormalNoise.create(new SimpleRandomSource(randomSource.nextLong()), -11, 1.0);
        this.spaghetti3dThicknessModulator = NormalNoise.create(new SimpleRandomSource(randomSource.nextLong()), -8, 1.0);
        this.spaghettiRoughnessNoise = NormalNoise.create(new SimpleRandomSource(randomSource.nextLong()), -5, 1.0);
        this.spaghettiRoughnessModulator = NormalNoise.create(new SimpleRandomSource(randomSource.nextLong()), -8, 1.0);
        this.bigEntranceNoiseSource = NormalNoise.create(new SimpleRandomSource(randomSource.nextLong()), -7, 0.4, 0.5, 1.0);
        this.layerNoiseSource = NormalNoise.create(new SimpleRandomSource(randomSource.nextLong()), -8, 1.0);
        this.cheeseNoiseSource = NormalNoise.create(new SimpleRandomSource(randomSource.nextLong()), -8, 0.5, 1.0, 2.0, 1.0, 2.0, 1.0, 0.0, 2.0, 0.0);
    }

    @Override
    public double modifyNoise(double d, int i, int j, int k) {
        boolean bl = d < 200.0;
        double e = this.getBigEntrances(i, j, k);
        double f = this.spaghettiRoughness(i, j, k);
        double g = this.getSpaghetti3d(i, j, k);
        if (bl) {
            double h = Math.min(e, g + f);
            return Math.min(d, h * 128.0 * 5.0);
        } else {
            double l = this.cheeseNoiseSource.getValue(i, j / 1.5, k);
            double m = Mth.clamp(l + 0.27, -1.0, 1.0);
            double n = (d - 200.0) / 100.0;
            double o = m + Mth.clampedLerp(0.5, 0.0, n);
            double p = this.getLayerizedCaverns(i, j, k);
            double q = this.getSpaghetti2d(i, j, k);
            double r = o + p;
            double s = Math.min(g, q) + f;
            double t = this.min(r, e, s);
            double u = Math.max(t, this.getPillars(i, j, k));
            return 128.0 * Mth.clamp(u, -1.0, 1.0);
        }
    }

    private double getBigEntrances(int i, int j, int k) {
        double d = 0.75;
        double e = 0.5;
        double f = 0.37;
        double g = this.bigEntranceNoiseSource.getValue(i * 0.75, j * 0.5, k * 0.75) + 0.37;
        int l = -10;
        double h = (j - -10) / 40.0;
        double m = 0.3;
        return g + Mth.clampedLerp(0.3, 0.0, h);
    }

    private double getPillars(int i, int j, int k) {
        double d = 0.0;
        double e = 2.0;
        double f = NoiseUtils.sampleNoiseAndMapToRange(this.pillarRarenessModulator, i, j, k, 0.0, 2.0);
        double g = 0.0;
        double h = 1.1;
        double l = NoiseUtils.sampleNoiseAndMapToRange(this.pillarThicknessModulator, i, j, k, 0.0, 1.1);
        l = Math.pow(l, 3.0);
        double m = 25.0;
        double n = 0.3;
        double o = this.pillarNoiseSource.getValue(i * 25.0, j * 0.3, k * 25.0);
        o = l * (o * 2.0 - f);
        return o > 0.03 ? o : Double.NEGATIVE_INFINITY;
    }

    private double getLayerizedCaverns(int i, int j, int k) {
        double d = this.layerNoiseSource.getValue(i, j * 8, k);
        return Mth.square(d) * 4.0;
    }

    private double getSpaghetti3d(int i, int j, int k) {
        double d = this.spaghetti3dRarityModulator.getValue(i * 2, j, k * 2);
        double e = Cavifier.QuantizedSpaghettiRarity.getSpaghettiRarity3D(d);
        double f = 0.065;
        double g = 0.088;
        double h = NoiseUtils.sampleNoiseAndMapToRange(this.spaghetti3dThicknessModulator, i, j, k, 0.065, 0.088);
        double l = sampleWithRarity(this.spaghetti3dNoiseSource1, i, j, k, e);
        double m = Math.abs(e * l) - h;
        double n = sampleWithRarity(this.spaghetti3dNoiseSource2, i, j, k, e);
        double o = Math.abs(e * n) - h;
        return clampToUnit(Math.max(m, o));
    }

    private double getSpaghetti2d(int i, int j, int k) {
        double d = this.spaghetti2dRarityModulator.getValue(i * 2, j, k * 2);
        double e = Cavifier.QuantizedSpaghettiRarity.getSphaghettiRarity2D(d);
        double f = 0.6;
        double g = 1.3;
        double h = NoiseUtils.sampleNoiseAndMapToRange(this.spaghetti2dThicknessModulator, i * 2, j, k * 2, 0.6, 1.3);
        double l = sampleWithRarity(this.spaghetti2dNoiseSource, i, j, k, e);
        double m = 0.083;
        double n = Math.abs(e * l) - 0.083 * h;
        int o = this.minCellY;
        int p = 8;
        double q = NoiseUtils.sampleNoiseAndMapToRange(this.spaghetti2dElevationModulator, i, 0.0, k, o, 8.0);
        double r = Math.abs(q - j / 8.0) - 1.0 * h;
        r = r * r * r;
        return clampToUnit(Math.max(r, n));
    }

    private double spaghettiRoughness(int i, int j, int k) {
        double d = NoiseUtils.sampleNoiseAndMapToRange(this.spaghettiRoughnessModulator, i, j, k, 0.0, 0.1);
        return (0.4 - Math.abs(this.spaghettiRoughnessNoise.getValue(i, j, k))) * d;
    }

    private static double clampToUnit(double d) {
        return Mth.clamp(d, -1.0, 1.0);
    }

    private static double sampleWithRarity(NormalNoise normalNoise, double d, double e, double f, double g) {
        return normalNoise.getValue(d / g, e / g, f / g);
    }

    private double min(double d, double e, double f) {
        return Math.min(Math.min(d, e), f);
    }

    static final class QuantizedSpaghettiRarity {
        private QuantizedSpaghettiRarity() {
        }

        static double getSphaghettiRarity2D(double d) {
            if (d < -0.75) {
                return 0.5;
            } else if (d < -0.5) {
                return 0.75;
            } else if (d < 0.5) {
                return 1.0;
            } else {
                return d < 0.75 ? 2.0 : 3.0;
            }
        }

        static double getSpaghettiRarity3D(double d) {
            if (d < -0.5) {
                return 0.75;
            } else if (d < 0.0) {
                return 1.0;
            } else {
                return d < 0.5 ? 1.5 : 2.0;
            }
        }
    }
}

