package net.minecraft;

import java.util.stream.IntStream;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.noise.OctavePerlinNoiseSampler;
import net.minecraft.util.math.noise.PerlinNoiseSampler;

public class class_5822 {
    private OctavePerlinNoiseSampler field_28774;
    private OctavePerlinNoiseSampler field_28775;
    private OctavePerlinNoiseSampler field_28776;

    public class_5822(
        OctavePerlinNoiseSampler octavePerlinNoiseSampler,
        OctavePerlinNoiseSampler octavePerlinNoiseSampler2,
        OctavePerlinNoiseSampler octavePerlinNoiseSampler3
    ) {
        this.field_28774 = octavePerlinNoiseSampler;
        this.field_28775 = octavePerlinNoiseSampler2;
        this.field_28776 = octavePerlinNoiseSampler3;
    }

    public class_5822(class_5819 lvt1) {
        this(
            new OctavePerlinNoiseSampler(lvt1, IntStream.rangeClosed(-15, 0)),
            new OctavePerlinNoiseSampler(lvt1, IntStream.rangeClosed(-15, 0)),
            new OctavePerlinNoiseSampler(lvt1, IntStream.rangeClosed(-7, 0))
        );
    }

    public double method_33657(int i, int j, int k, double d, double e, double f, double g) {
        double h = 0.0;
        double l = 0.0;
        double m = 0.0;
        boolean bl = true;
        double n = 1.0;

        for (int o = 0; o < 16; o++) {
            double p = OctavePerlinNoiseSampler.maintainPrecision(i * d * n);
            double q = OctavePerlinNoiseSampler.maintainPrecision(j * e * n);
            double r = OctavePerlinNoiseSampler.maintainPrecision(k * d * n);
            double s = e * n;
            PerlinNoiseSampler perlinNoiseSampler = this.field_28774.getOctave(o);
            if (perlinNoiseSampler != null) {
                h += perlinNoiseSampler.sample(p, q, r, s, j * s) / n;
            }

            PerlinNoiseSampler perlinNoiseSampler2 = this.field_28775.getOctave(o);
            if (perlinNoiseSampler2 != null) {
                l += perlinNoiseSampler2.sample(p, q, r, s, j * s) / n;
            }

            if (o < 8) {
                PerlinNoiseSampler perlinNoiseSampler3 = this.field_28776.getOctave(o);
                if (perlinNoiseSampler3 != null) {
                    m += perlinNoiseSampler3.sample(
                            OctavePerlinNoiseSampler.maintainPrecision(i * f * n),
                            OctavePerlinNoiseSampler.maintainPrecision(j * g * n),
                            OctavePerlinNoiseSampler.maintainPrecision(k * f * n),
                            g * n,
                            j * g * n
                        )
                        / n;
                }
            }

            n /= 2.0;
        }

        return MathHelper.clampedLerp(h / 512.0, l / 512.0, (m / 10.0 + 1.0) / 2.0);
    }
}

