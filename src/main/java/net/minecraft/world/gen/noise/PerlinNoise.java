package net.minecraft.world.gen.noise;

import java.util.Random;
import net.minecraft.unmapped.C_03642095;
import net.minecraft.unmapped.C_44925771;

public class PerlinNoise implements C_03642095 {
    private final C_44925771[] noiseLevels;
    private final int levels;

    public PerlinNoise(Random random, int i) {
        this.levels = i;
        this.noiseLevels = new C_44925771[i];

        for (int j = 0; j < i; j++) {
            this.noiseLevels[j] = new C_44925771(random);
        }
    }

    public double noise(double d, double e, double f) {
        return this.m_30672920(d, e, f, 0.0, 0.0, false);
    }

    public double m_30672920(double d, double e, double f, double g, double h, boolean bl) {
        double i = 0.0;
        double j = 1.0;

        for (int k = 0; k < this.levels; k++) {
            i += this.noiseLevels[k]
                    .m_68123058(this.m_56636088(d * j), bl ? -this.noiseLevels[k].f_55687024 : this.m_56636088(e * j), this.m_56636088(f * j), g * j, h * j)
                / j;
            j /= 2.0;
        }

        return i;
    }

    private double m_56636088(double d) {
        return d - Math.floor(d / 3.3554432E7 + 0.5) * 3.3554432E7;
    }

    @Override
    public double m_57173269(double d, double e, double f, double g) {
        return this.m_30672920(d, e, 0.0, f, g, false);
    }
}

