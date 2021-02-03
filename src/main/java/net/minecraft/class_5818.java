package net.minecraft;

import javax.annotation.Nullable;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.noise.OctavePerlinNoiseSampler;
import net.minecraft.util.math.noise.SimplexNoiseSampler;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.biome.source.TheEndBiomeSource;
import net.minecraft.world.gen.chunk.GenerationShapeConfig;

public class class_5818 {
    private static final float[] field_28749 = Util.make(new float[25], fs -> {
        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                float f = 10.0F / MathHelper.sqrt(i * i + j * j + 0.2F);
                fs[i + 2 + (j + 2) * 5] = f;
            }
        }
    });
    private final BiomeSource field_28750;
    private final int field_28751;
    private final int field_28752;
    private final int field_28753;
    private final GenerationShapeConfig field_28754;
    private final class_5822 field_28755;
    @Nullable
    private final SimplexNoiseSampler field_28756;
    private final OctavePerlinNoiseSampler field_28757;
    private final double field_28758;
    private final double field_28759;
    private final double field_28760;
    private final double field_28761;
    private final double field_28762;
    private final double field_28763;
    private final double field_28764;
    private final double field_28765;

    public class_5818(
        BiomeSource biomeSource,
        int i,
        int j,
        int k,
        GenerationShapeConfig generationShapeConfig,
        class_5822 lvt6,
        @Nullable SimplexNoiseSampler simplexNoiseSampler,
        OctavePerlinNoiseSampler octavePerlinNoiseSampler
    ) {
        this.field_28751 = i;
        this.field_28752 = j;
        this.field_28750 = biomeSource;
        this.field_28753 = k;
        this.field_28754 = generationShapeConfig;
        this.field_28755 = lvt6;
        this.field_28756 = simplexNoiseSampler;
        this.field_28757 = octavePerlinNoiseSampler;
        this.field_28758 = generationShapeConfig.getTopSlide().getTarget();
        this.field_28759 = generationShapeConfig.getTopSlide().getSize();
        this.field_28760 = generationShapeConfig.getTopSlide().getOffset();
        this.field_28761 = generationShapeConfig.getBottomSlide().getTarget();
        this.field_28762 = generationShapeConfig.getBottomSlide().getSize();
        this.field_28763 = generationShapeConfig.getBottomSlide().getOffset();
        this.field_28764 = generationShapeConfig.getDensityFactor();
        this.field_28765 = generationShapeConfig.getDensityOffset();
    }

    public void method_33648(double[] ds, int i, int j, GenerationShapeConfig generationShapeConfig, int k, int l, int m) {
        double d;
        double e;
        if (this.field_28756 != null) {
            d = TheEndBiomeSource.getNoiseAt(this.field_28756, i, j) - 8.0F;
            if (d > 0.0) {
                e = 0.25;
            } else {
                e = 1.0;
            }
        } else {
            float g = 0.0F;
            float h = 0.0F;
            float n = 0.0F;
            int o = 2;
            int p = k;
            float q = this.field_28750.getBiomeForNoiseGen(i, p, j).getDepth();

            for (int r = -2; r <= 2; r++) {
                for (int s = -2; s <= 2; s++) {
                    Biome biome = this.field_28750.getBiomeForNoiseGen(i + r, p, j + s);
                    float t = biome.getDepth();
                    float u = biome.getScale();
                    float v;
                    float w;
                    if (generationShapeConfig.isAmplified() && t > 0.0F) {
                        v = 1.0F + t * 2.0F;
                        w = 1.0F + u * 4.0F;
                    } else {
                        v = t;
                        w = u;
                    }

                    float z = t > q ? 0.5F : 1.0F;
                    float ab = z * field_28749[r + 2 + (s + 2) * 5] / (v + 2.0F);
                    g += w * ab;
                    h += v * ab;
                    n += ab;
                }
            }

            float bb = h / n;
            float cb = g / n;
            double db = bb * 0.5F - 0.125F;
            double eb = cb * 0.9F + 0.1F;
            d = db * 0.265625;
            e = 96.0 / eb;
        }

        double hb = 684.412 * generationShapeConfig.getSampling().getXZScale();
        double ib = 684.412 * generationShapeConfig.getSampling().getYScale();
        double jb = hb / generationShapeConfig.getSampling().getXZFactor();
        double kb = ib / generationShapeConfig.getSampling().getYFactor();
        double lb = generationShapeConfig.hasRandomDensityOffset() ? this.method_33647(i, j) : 0.0;

        for (int mb = 0; mb <= m; mb++) {
            int nb = mb + l;
            double ob = this.field_28755.method_33657(i, nb, j, hb, ib, jb, kb);
            double pb = this.method_33646(nb, d, e, lb) + ob;
            pb = this.method_33645(pb, nb);
            ds[mb] = pb;
        }
    }

    private double method_33646(int i, double d, double e, double f) {
        double g = 1.0 - i * 2.0 / 32.0 + f;
        double h = g * this.field_28764 + this.field_28765;
        double j = (h + d) * e;
        return j * (j > 0.0 ? 4 : 1);
    }

    private double method_33645(double d, int i) {
        int j = MathHelper.floorDiv(this.field_28754.getMinimumY(), this.field_28752);
        int k = i - j;
        if (this.field_28759 > 0.0) {
            double e = (this.field_28753 - k - this.field_28760) / this.field_28759;
            d = MathHelper.clampedLerp(this.field_28758, d, e);
        }

        if (this.field_28762 > 0.0) {
            double f = (k - this.field_28763) / this.field_28762;
            d = MathHelper.clampedLerp(this.field_28761, d, f);
        }

        return d;
    }

    private double method_33647(int i, int j) {
        double d = this.field_28757.sample(i * 200, 10.0, j * 200, 1.0, 0.0, true);
        double e;
        if (d < 0.0) {
            e = -d * 0.3;
        } else {
            e = d;
        }

        double g = e * 24.575625 - 2.0;
        return g < 0.0 ? g * 0.009486607142857142 : Math.min(g, 1.0) * 0.006640625;
    }
}

