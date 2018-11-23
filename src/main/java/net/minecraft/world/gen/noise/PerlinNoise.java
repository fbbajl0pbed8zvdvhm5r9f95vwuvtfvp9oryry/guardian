package net.minecraft.world.gen.noise;

import java.util.Random;
import net.minecraft.unmapped.C_03642095;
import net.minecraft.unmapped.C_44925771;
import net.minecraft.util.math.MathHelper;

public class PerlinNoise implements C_03642095 {
    private final C_44925771[] noiseLevels;

    public PerlinNoise(Random random, int i) {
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

        for (C_44925771 c_44925771 : this.noiseLevels) {
            i += c_44925771.m_68123058(m_56636088(d * j), bl ? -c_44925771.f_55687024 : m_56636088(e * j), m_56636088(f * j), g * j, h * j) / j;
            j /= 2.0;
        }

        return i;
    }

    public C_44925771 m_72972050(int i) {
        return this.noiseLevels[i];
    }

    public static double m_56636088(double d) {
        return d - MathHelper.lfloor(d / 3.3554432E7 + 0.5) * 3.3554432E7;
    }

    @Override
    public double m_57173269(double d, double e, double f, double g) {
        return this.m_30672920(d, e, 0.0, f, g, false);
    }
}

