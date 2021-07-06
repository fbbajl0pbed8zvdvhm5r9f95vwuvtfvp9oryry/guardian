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
    private final NormalNoise caveEntranceNoiseSource;
    private final NormalNoise cheeseNoiseSource;
    private static final int CHEESE_NOISE_RANGE = 128;
    private static final int SURFACE_DENSITY_THRESHOLD = 170;

    public Cavifier(RandomSource random, int minCellY) {
        this.minCellY = minCellY;
        this.pillarNoiseSource = NormalNoise.create(new SimpleRandomSource(random.nextLong()), -7, 1.0, 1.0);
        this.pillarRarenessModulator = NormalNoise.create(new SimpleRandomSource(random.nextLong()), -8, 1.0);
        this.pillarThicknessModulator = NormalNoise.create(new SimpleRandomSource(random.nextLong()), -8, 1.0);
        this.spaghetti2dNoiseSource = NormalNoise.create(new SimpleRandomSource(random.nextLong()), -7, 1.0);
        this.spaghetti2dElevationModulator = NormalNoise.create(new SimpleRandomSource(random.nextLong()), -8, 1.0);
        this.spaghetti2dRarityModulator = NormalNoise.create(new SimpleRandomSource(random.nextLong()), -11, 1.0);
        this.spaghetti2dThicknessModulator = NormalNoise.create(new SimpleRandomSource(random.nextLong()), -11, 1.0);
        this.spaghetti3dNoiseSource1 = NormalNoise.create(new SimpleRandomSource(random.nextLong()), -7, 1.0);
        this.spaghetti3dNoiseSource2 = NormalNoise.create(new SimpleRandomSource(random.nextLong()), -7, 1.0);
        this.spaghetti3dRarityModulator = NormalNoise.create(new SimpleRandomSource(random.nextLong()), -11, 1.0);
        this.spaghetti3dThicknessModulator = NormalNoise.create(new SimpleRandomSource(random.nextLong()), -8, 1.0);
        this.spaghettiRoughnessNoise = NormalNoise.create(new SimpleRandomSource(random.nextLong()), -5, 1.0);
        this.spaghettiRoughnessModulator = NormalNoise.create(new SimpleRandomSource(random.nextLong()), -8, 1.0);
        this.caveEntranceNoiseSource = NormalNoise.create(new SimpleRandomSource(random.nextLong()), -8, 1.0, 1.0, 1.0);
        this.layerNoiseSource = NormalNoise.create(new SimpleRandomSource(random.nextLong()), -8, 1.0);
        this.cheeseNoiseSource = NormalNoise.create(new SimpleRandomSource(random.nextLong()), -8, 0.5, 1.0, 2.0, 1.0, 2.0, 1.0, 0.0, 2.0, 0.0);
    }

    /**
     * Note: this method takes the coordinates in a different order to all other usages of {@link NoiseModifier}.
     */
    @Override
    public double modifyNoise(double noise, int y, int z, int x) {
        boolean bl = noise < 170.0;
        double d = this.spaghettiRoughness(x, y, z);
        double e = this.getSpaghetti3d(x, y, z);
        if (bl) {
            return Math.min(noise, (e + d) * 128.0 * 5.0);
        }

        double f = this.cheeseNoiseSource.getValue(x, y / 1.5, z);
        double g = Mth.clamp(f + 0.25, -1.0, 1.0);
        double h = (30 - y) / 8.0F;
        double i = g + Mth.clampedLerp(0.5, 0.0, h);
        double j = this.getLayerizedCaverns(x, y, z);
        double k = this.getSpaghetti2d(x, y, z);
        double l = i + j;
        double m = Math.min(l, Math.min(e, k) + d);
        double n = Math.max(m, this.getPillars(x, y, z));
        return 128.0 * Mth.clamp(n, -1.0, 1.0);
    }

    private double addEntrances(double noise, int x, int y, int z) {
        double d = this.caveEntranceNoiseSource.getValue(x * 2, y, z * 2);
        d = NoiseUtils.biasTowardsExtreme(d, 1.0);
        int i = 0;
        double e = (y - 0) / 40.0;
        d += Mth.clampedLerp(0.5, noise, e);
        double f = 3.0;
        d = 4.0 * d + 3.0;
        return Math.min(noise, d);
    }

    private double getPillars(int x, int y, int z) {
        double d = 0.0;
        double e = 2.0;
        double f = NoiseUtils.sampleNoiseAndMapToRange(this.pillarRarenessModulator, x, y, z, 0.0, 2.0);
        double g = 0.0;
        double h = 1.1;
        double i = NoiseUtils.sampleNoiseAndMapToRange(this.pillarThicknessModulator, x, y, z, 0.0, 1.1);
        i = Math.pow(i, 3.0);
        double j = 25.0;
        double k = 0.3;
        double l = this.pillarNoiseSource.getValue(x * 25.0, y * 0.3, z * 25.0);
        l = i * (l * 2.0 - f);
        return l > 0.03 ? l : Double.NEGATIVE_INFINITY;
    }

    private double getLayerizedCaverns(int x, int y, int z) {
        double d = this.layerNoiseSource.getValue(x, y * 8, z);
        return Mth.square(d) * 4.0;
    }

    private double getSpaghetti3d(int x, int y, int z) {
        double d = this.spaghetti3dRarityModulator.getValue(x * 2, y, z * 2);
        double e = Cavifier.QuantizedSpaghettiRarity.getSpaghettiRarity3D(d);
        double f = 0.065;
        double g = 0.088;
        double h = NoiseUtils.sampleNoiseAndMapToRange(this.spaghetti3dThicknessModulator, x, y, z, 0.065, 0.088);
        double i = sampleWithRarity(this.spaghetti3dNoiseSource1, x, y, z, e);
        double j = Math.abs(e * i) - h;
        double k = sampleWithRarity(this.spaghetti3dNoiseSource2, x, y, z, e);
        double l = Math.abs(e * k) - h;
        return clampToUnit(Math.max(j, l));
    }

    private double getSpaghetti2d(int x, int y, int z) {
        double d = this.spaghetti2dRarityModulator.getValue(x * 2, y, z * 2);
        double e = Cavifier.QuantizedSpaghettiRarity.getSphaghettiRarity2D(d);
        double f = 0.6;
        double g = 1.3;
        double h = NoiseUtils.sampleNoiseAndMapToRange(this.spaghetti2dThicknessModulator, x * 2, y, z * 2, 0.6, 1.3);
        double i = sampleWithRarity(this.spaghetti2dNoiseSource, x, y, z, e);
        double j = 0.083;
        double k = Math.abs(e * i) - 0.083 * h;
        int l = this.minCellY;
        int m = 8;
        double n = NoiseUtils.sampleNoiseAndMapToRange(this.spaghetti2dElevationModulator, x, 0.0, z, l, 8.0);
        double o = Math.abs(n - y / 8.0) - 1.0 * h;
        o = o * o * o;
        return clampToUnit(Math.max(o, k));
    }

    private double spaghettiRoughness(int x, int y, int z) {
        double d = NoiseUtils.sampleNoiseAndMapToRange(this.spaghettiRoughnessModulator, x, y, z, 0.0, 0.1);
        return (0.4 - Math.abs(this.spaghettiRoughnessNoise.getValue(x, y, z))) * d;
    }

    private static double clampToUnit(double value) {
        return Mth.clamp(value, -1.0, 1.0);
    }

    private static double sampleWithRarity(NormalNoise noise, double x, double y, double z, double frequency) {
        return noise.getValue(x / frequency, y / frequency, z / frequency);
    }

    static final class QuantizedSpaghettiRarity {
        private QuantizedSpaghettiRarity() {
        }

        static double getSphaghettiRarity2D(double rarityModulator) {
            if (rarityModulator < -0.75) {
                return 0.5;
            } else if (rarityModulator < -0.5) {
                return 0.75;
            } else if (rarityModulator < 0.5) {
                return 1.0;
            } else {
                return rarityModulator < 0.75 ? 2.0 : 3.0;
            }
        }

        static double getSpaghettiRarity3D(double rarityModulator) {
            if (rarityModulator < -0.5) {
                return 0.75;
            } else if (rarityModulator < 0.0) {
                return 1.0;
            } else {
                return rarityModulator < 0.5 ? 1.5 : 2.0;
            }
        }
    }
}

