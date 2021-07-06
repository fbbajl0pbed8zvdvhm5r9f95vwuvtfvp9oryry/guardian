package net.minecraft.world.level.levelgen.synth;

import net.minecraft.util.Mth;

public class NoiseUtils {
    /**
     * Samples the value of {@code noise}, and maps it linearly to the range [{@code min}, {@code max}].
     */
    public static double sampleNoiseAndMapToRange(NormalNoise noise, double x, double y, double z, double min, double max) {
        double d = noise.getValue(x, y, z);
        return Mth.map(d, -1.0, 1.0, min, max);
    }

    /**
     * Takes an input value and biases it using a sine function towards two larger magnitude values.
     * 
     * @param value A value in the range [-1, 1]
     * @param bias The effect of the bias. At {@code 0.0}, there will be no bias. Mojang only uses {@code 1.0} here.
     */
    public static double biasTowardsExtreme(double value, double bias) {
        return value + Math.sin(Math.PI * value) * bias / Math.PI;
    }
}

