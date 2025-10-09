package net.minecraft.util;

import it.unimi.dsi.fastutil.objects.Reference2DoubleArrayMap;
import it.unimi.dsi.fastutil.objects.Reference2DoubleMap.Entry;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeAccess;

public class CubicSampler {
    private static final int FIRST_SEGMENT_OFFSET = 2;
    private static final int NUM_SEGMENTS = 6;
    private static final double[] DENSITY_CURVE = new double[]{0.0, 1.0, 4.0, 6.0, 4.0, 1.0, 0.0};
    @Nullable
    private BiomeAccess field_63260;
    private Vec3d field_63261 = Vec3d.ZERO;
    private final Reference2DoubleArrayMap<RegistryEntry<Biome>> field_63262 = new Reference2DoubleArrayMap<>();

    private void method_75040() {
        if (this.field_63262.isEmpty() && this.field_63260 != null) {
            Vec3d vec3d = this.field_63261.subtract(2.0, 2.0, 2.0).multiply(0.25);
            int i = MathHelper.floor(vec3d.getX());
            int j = MathHelper.floor(vec3d.getY());
            int k = MathHelper.floor(vec3d.getZ());
            double d = vec3d.getX() - i;
            double e = vec3d.getY() - j;
            double f = vec3d.getZ() - k;

            for (int l = 0; l < 6; l++) {
                double g = MathHelper.lerp(f, DENSITY_CURVE[l + 1], DENSITY_CURVE[l]);
                int m = k - 2 + l;

                for (int n = 0; n < 6; n++) {
                    double h = MathHelper.lerp(d, DENSITY_CURVE[n + 1], DENSITY_CURVE[n]);
                    int o = i - 2 + n;

                    for (int p = 0; p < 6; p++) {
                        double q = MathHelper.lerp(e, DENSITY_CURVE[p + 1], DENSITY_CURVE[p]);
                        int r = j - 2 + p;
                        double s = h * q * g;
                        RegistryEntry<Biome> registryEntry = this.field_63260.getBiomeForNoiseGen(o, r, m);
                        this.field_63262.mergeDouble(registryEntry, s, Double::sum);
                    }
                }
            }
        }
    }

    public Vec3d method_75042(Function<RegistryEntry<Biome>, Vec3d> function) {
        this.method_75040();
        if (this.field_63262.isEmpty()) {
            return Vec3d.ZERO;
        }

        if (this.field_63262.size() == 1) {
            RegistryEntry<Biome> registryEntry = this.field_63262.keySet().iterator().next();
            return function.apply(registryEntry);
        }

        double d = 0.0;
        Vec3d vec3d = Vec3d.ZERO;

        for (Entry<RegistryEntry<Biome>> entry : this.field_63262.reference2DoubleEntrySet()) {
            RegistryEntry<Biome> registryEntry2 = entry.getKey();
            double e = entry.getDoubleValue();
            d += e;
            vec3d = vec3d.add(function.apply(registryEntry2).multiply(e));
        }

        return vec3d.multiply(1.0 / d);
    }

    public void method_75041(BiomeAccess biomeAccess, Vec3d vec3d) {
        this.field_63260 = biomeAccess;
        this.field_63261 = vec3d;
        this.field_63262.clear();
    }
}

