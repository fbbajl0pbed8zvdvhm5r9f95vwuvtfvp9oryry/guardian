package net.minecraft.world.gen.noise;

import java.util.Random;
import net.minecraft.unmapped.C_5077341;
import net.minecraft.unmapped.C_6457187;
import net.minecraft.util.math.MathHelper;

public class PerlinNoise implements C_6457187 {
    private final C_5077341[] noiseLevels;

    public PerlinNoise(Random random, int i) {
        this.noiseLevels = new C_5077341[i];

        for (int j = 0; j < i; j++) {
            this.noiseLevels[j] = new C_5077341(random);
        }
    }

    public double noise(double d, double e, double f) {
        return this.m_1554066(d, e, f, 0.0, 0.0, false);
    }

    public double m_1554066(double d, double e, double f, double g, double h, boolean bl) {
        double i = 0.0;
        double j = 1.0;

        for (C_5077341 c_5077341 : this.noiseLevels) {
            i += c_5077341.m_1370863(m_4639895(d * j), bl ? -c_5077341.f_6671886 : m_4639895(e * j), m_4639895(f * j), g * j, h * j) / j;
            j /= 2.0;
        }

        return i;
    }

    public C_5077341 m_7770552(int i) {
        return this.noiseLevels[i];
    }

    public static double m_4639895(double d) {
        return d - MathHelper.lfloor(d / 3.3554432E7 + 0.5) * 3.3554432E7;
    }

    @Override
    public double m_3601754(double d, double e, double f, double g) {
        return this.m_1554066(d, e, 0.0, f, g, false);
    }
}

