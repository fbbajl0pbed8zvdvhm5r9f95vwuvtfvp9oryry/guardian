package net.minecraft.world.biome;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LayeredBiomeSource;

public class SingletonBiomeSource extends LayeredBiomeSource {
    private Biome biome;
    private float field_4719;

    public SingletonBiomeSource(Biome var1, float var2) {
        this.biome = var1;
        this.field_4719 = var2;
    }

    @Override
    public Biome getBiomeAt(BlockPos var1) {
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
    public BlockPos method_3855(int var1, int var2, int var3, List var4, Random var5) {
        return var4.contains(this.biome) ? new BlockPos(var1 - var3 + var5.nextInt(var3 * 2 + 1), 0, var2 - var3 + var5.nextInt(var3 * 2 + 1)) : null;
    }

    @Override
    public boolean isValid(int var1, int var2, int var3, List var4) {
        return var4.contains(this.biome);
    }
}

