package net.minecraft.world.level.levelgen;

import java.util.Random;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.synth.NoiseUtils;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public class NoodleCavifier {
    private static final int NOODLES_MAX_Y = 30;
    private static final double SPACING_AND_STRAIGHTNESS = 1.5;
    private static final double XZ_FREQUENCY = 2.6666666666666665;
    private static final double Y_FREQUENCY = 2.6666666666666665;
    private final NormalNoise toggleNoiseSource;
    private final NormalNoise thicknessNoiseSource;
    private final NormalNoise noodleANoiseSource;
    private final NormalNoise noodleBNoiseSource;

    public NoodleCavifier(long seed) {
        Random random = new Random(seed);
        this.toggleNoiseSource = NormalNoise.create(new SimpleRandomSource(random.nextLong()), -8, 1.0);
        this.thicknessNoiseSource = NormalNoise.create(new SimpleRandomSource(random.nextLong()), -8, 1.0);
        this.noodleANoiseSource = NormalNoise.create(new SimpleRandomSource(random.nextLong()), -7, 1.0);
        this.noodleBNoiseSource = NormalNoise.create(new SimpleRandomSource(random.nextLong()), -7, 1.0);
    }

    public void fillToggleNoiseColumn(double[] noiseValues, int cellX, int cellZ, int minCellY, int cellCountY) {
        this.fillNoiseColumn(noiseValues, cellX, cellZ, minCellY, cellCountY, this.toggleNoiseSource, 1.0);
    }

    public void fillThicknessNoiseColumn(double[] noiseValues, int cellX, int cellZ, int minCellY, int cellCountY) {
        this.fillNoiseColumn(noiseValues, cellX, cellZ, minCellY, cellCountY, this.thicknessNoiseSource, 1.0);
    }

    public void fillRidgeANoiseColumn(double[] noiseValues, int cellX, int cellZ, int minCellY, int cellCountY) {
        this.fillNoiseColumn(noiseValues, cellX, cellZ, minCellY, cellCountY, this.noodleANoiseSource, 2.6666666666666665, 2.6666666666666665);
    }

    public void fillRidgeBNoiseColumn(double[] noiseValues, int cellX, int cellZ, int minCellY, int cellCountY) {
        this.fillNoiseColumn(noiseValues, cellX, cellZ, minCellY, cellCountY, this.noodleBNoiseSource, 2.6666666666666665, 2.6666666666666665);
    }

    public void fillNoiseColumn(double[] noiseValues, int cellX, int cellZ, int minCellY, int cellCountY, NormalNoise noise, double frequency) {
        this.fillNoiseColumn(noiseValues, cellX, cellZ, minCellY, cellCountY, noise, frequency, frequency);
    }

    public void fillNoiseColumn(
        double[] noiseValues, int cellX, int cellZ, int minCellY, int cellCountY, NormalNoise noise, double horizontalFrequency, double verticalFrequency
    ) {
        int i = 8;
        int j = 4;

        for (int k = 0; k < cellCountY; k++) {
            int l = k + minCellY;
            int m = cellX * 4;
            int n = l * 8;
            int o = cellZ * 4;
            double d;
            if (n < 38) {
                d = NoiseUtils.sampleNoiseAndMapToRange(noise, m * horizontalFrequency, n * verticalFrequency, o * horizontalFrequency, -1.0, 1.0);
            } else {
                d = 1.0;
            }

            noiseValues[k] = d;
        }
    }

    public double noodleCavify(double noise, int x, int y, int z, double toggle, double thickness, double ridgeA, double ridgeB, int minY) {
        if (y > 30 || y < minY + 4) {
            return noise;
        }

        if (noise < 0.0) {
            return noise;
        }

        if (toggle < 0.0) {
            return noise;
        }

        double d = 0.05;
        double e = 0.1;
        double f = Mth.clampedMap(thickness, -1.0, 1.0, 0.05, 0.1);
        double g = Math.abs(1.5 * ridgeA) - f;
        double h = Math.abs(1.5 * ridgeB) - f;
        double i = Math.max(g, h);
        return Math.min(noise, i);
    }
}

