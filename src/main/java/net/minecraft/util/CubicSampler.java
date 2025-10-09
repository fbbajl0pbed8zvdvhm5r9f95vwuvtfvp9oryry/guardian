package net.minecraft.util;

import it.unimi.dsi.fastutil.objects.Reference2DoubleArrayMap;
import it.unimi.dsi.fastutil.objects.Reference2DoubleMap.Entry;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.phys.Vec3;

public class CubicSampler {
    private static final int GAUSSIAN_SAMPLE_RADIUS = 2;
    private static final int GAUSSIAN_SAMPLE_BREADTH = 6;
    private static final double[] GAUSSIAN_SAMPLE_KERNEL = new double[]{0.0, 1.0, 4.0, 6.0, 4.0, 1.0, 0.0};
    @Nullable
    private BiomeManager biomeManager;
    private Vec3 position = Vec3.ZERO;
    private final Reference2DoubleArrayMap<Holder<Biome>> weights = new Reference2DoubleArrayMap<>();

    private void computeWeights() {
        if (this.weights.isEmpty() && this.biomeManager != null) {
            Vec3 vec3 = this.position.subtract(2.0, 2.0, 2.0).scale(0.25);
            int i = Mth.floor(vec3.x());
            int j = Mth.floor(vec3.y());
            int k = Mth.floor(vec3.z());
            double d = vec3.x() - i;
            double e = vec3.y() - j;
            double f = vec3.z() - k;

            for (int l = 0; l < 6; l++) {
                double g = Mth.lerp(f, GAUSSIAN_SAMPLE_KERNEL[l + 1], GAUSSIAN_SAMPLE_KERNEL[l]);
                int m = k - 2 + l;

                for (int n = 0; n < 6; n++) {
                    double h = Mth.lerp(d, GAUSSIAN_SAMPLE_KERNEL[n + 1], GAUSSIAN_SAMPLE_KERNEL[n]);
                    int o = i - 2 + n;

                    for (int p = 0; p < 6; p++) {
                        double q = Mth.lerp(e, GAUSSIAN_SAMPLE_KERNEL[p + 1], GAUSSIAN_SAMPLE_KERNEL[p]);
                        int r = j - 2 + p;
                        double s = h * q * g;
                        Holder<Biome> holder = this.biomeManager.getNoiseBiomeAtQuart(o, r, m);
                        this.weights.mergeDouble(holder, s, Double::sum);
                    }
                }
            }
        }
    }

    public Vec3 sampleVec3(Function<Holder<Biome>, Vec3> function) {
        this.computeWeights();
        if (this.weights.isEmpty()) {
            return Vec3.ZERO;
        }

        if (this.weights.size() == 1) {
            Holder<Biome> holder = this.weights.keySet().iterator().next();
            return function.apply(holder);
        }

        double d = 0.0;
        Vec3 vec3 = Vec3.ZERO;

        for (Entry<Holder<Biome>> entry : this.weights.reference2DoubleEntrySet()) {
            Holder<Biome> holder2 = entry.getKey();
            double e = entry.getDoubleValue();
            d += e;
            vec3 = vec3.add(function.apply(holder2).scale(e));
        }

        return vec3.scale(1.0 / d);
    }

    public void update(BiomeManager biomeManager, Vec3 vec3) {
        this.biomeManager = biomeManager;
        this.position = vec3;
        this.weights.clear();
    }
}

