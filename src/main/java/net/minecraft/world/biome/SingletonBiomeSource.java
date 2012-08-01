package net.minecraft.world.biome;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.LayeredBiomeSource;

public class SingletonBiomeSource extends LayeredBiomeSource {
    private Biome biome;
    private float field_4718;
    private float field_4719;

    public SingletonBiomeSource(Biome var1, float var2, float var3) {
        this.biome = var1;
        this.field_4718 = var2;
        this.field_4719 = var3;
    }

    @Override
    public Biome method_3853(int var1, int var2) {
        return this.biome;
    }

    @Override
    public Biome[] method_3857(Biome[] var1, int var2, int var3, int var4, int var5) {
        if (var1 == null || var1.length < var4 * var5) {
            var1 = new Biome[var4 * var5];
        }

        Arrays.fill(var1, 0, var4 * var5, this.biome);
        return var1;
    }

    @Override
    public float[] method_3860(float[] var1, int var2, int var3, int var4, int var5) {
        if (var1 == null || var1.length < var4 * var5) {
            var1 = new float[var4 * var5];
        }

        Arrays.fill(var1, 0, var4 * var5, this.field_4718);
        return var1;
    }

    @Override
    public float[] method_3856(float[] var1, int var2, int var3, int var4, int var5) {
        if (var1 == null || var1.length < var4 * var5) {
            var1 = new float[var4 * var5];
        }

        Arrays.fill(var1, 0, var4 * var5, this.field_4719);
        return var1;
    }

    @Override
    public Biome[] method_3861(Biome[] var1, int var2, int var3, int var4, int var5) {
        if (var1 == null || var1.length < var4 * var5) {
            var1 = new Biome[var4 * var5];
        }

        Arrays.fill(var1, 0, var4 * var5, this.biome);
        return var1;
    }

    @Override
    public Biome[] method_3858(Biome[] var1, int var2, int var3, int var4, int var5, boolean var6) {
        return this.method_3861(var1, var2, var3, var4, var5);
    }

    @Override
    public Vec3i method_3855(int var1, int var2, int var3, List var4, Random var5) {
        return var4.contains(this.biome) ? new Vec3i(var1 - var3 + var5.nextInt(var3 * 2 + 1), 0, var2 - var3 + var5.nextInt(var3 * 2 + 1)) : null;
    }

    @Override
    public boolean isValid(int var1, int var2, int var3, List var4) {
        return var4.contains(this.biome);
    }
}

