package net.minecraft.world.biome.source;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;

public class FixedBiomeSource extends BiomeSource {
    private Biome biome;
    private float temperature;
    private float downfall;

    public FixedBiomeSource(Biome var1, float var2, float var3) {
        this.biome = var1;
        this.temperature = var2;
        this.downfall = var3;
    }

    @Override
    public Biome getBiome(int var1, int var2) {
        return this.biome;
    }

    @Override
    public Biome[] getNoiseBiomes(Biome[] var1, int var2, int var3, int var4, int var5) {
        if (var1 == null || var1.length < var4 * var5) {
            var1 = new Biome[var4 * var5];
        }

        Arrays.fill(var1, 0, var4 * var5, this.biome);
        return var1;
    }

    @Override
    public float[] getTemperatures(float[] var1, int var2, int var3, int var4, int var5) {
        if (var1 == null || var1.length < var4 * var5) {
            var1 = new float[var4 * var5];
        }

        Arrays.fill(var1, 0, var4 * var5, this.temperature);
        return var1;
    }

    @Override
    public float[] getDownfalls(float[] var1, int var2, int var3, int var4, int var5) {
        if (var1 == null || var1.length < var4 * var5) {
            var1 = new float[var4 * var5];
        }

        Arrays.fill(var1, 0, var4 * var5, this.downfall);
        return var1;
    }

    @Override
    public Biome[] getBiomes(Biome[] var1, int var2, int var3, int var4, int var5) {
        if (var1 == null || var1.length < var4 * var5) {
            var1 = new Biome[var4 * var5];
        }

        Arrays.fill(var1, 0, var4 * var5, this.biome);
        return var1;
    }

    @Override
    public Biome[] getBiomes(Biome[] var1, int var2, int var3, int var4, int var5, boolean var6) {
        return this.getBiomes(var1, var2, var3, var4, var5);
    }

    @Override
    public BlockPos findBiome(int var1, int var2, int var3, List<Biome> var4, Random var5) {
        return var4.contains(this.biome) ? new BlockPos(var1 - var3 + var5.nextInt(var3 * 2 + 1), 0, var2 - var3 + var5.nextInt(var3 * 2 + 1)) : null;
    }

    @Override
    public boolean isBiomeWithin(int var1, int var2, int var3, List<Biome> var4) {
        return var4.contains(this.biome);
    }
}

