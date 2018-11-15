package net.minecraft.world.gen.noise;

import java.util.Random;
import net.minecraft.unmapped.C_6457187;

public class PerlinSimplexNoise implements C_6457187 {
    private final SimplexNoise[] noiseLevels;
    private final int levels;

    public PerlinSimplexNoise(Random random, int i) {
        this.levels = i;
        this.noiseLevels = new SimplexNoise[i];

        for (int j = 0; j < i; j++) {
            this.noiseLevels[j] = new SimplexNoise(random);
        }
    }

    public double getValue(double d, double e) {
        return this.m_2105084(d, e, false);
    }

    public double m_2105084(double d, double e, boolean bl) {
        double f = 0.0;
        double g = 1.0;

        for (int i = 0; i < this.levels; i++) {
            f += this.noiseLevels[i].getValue(d * g + (bl ? this.noiseLevels[i].offsetX : 0.0), e * g + (bl ? this.noiseLevels[i].offsetY : 0.0)) / g;
            g /= 2.0;
        }

        return f;
    }

    @Override
    public double m_3601754(double d, double e, double f, double g) {
        return this.m_2105084(d, e, true) * 0.55;
    }
}

