package net.minecraft.world.biome.source;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeCache;
import net.minecraft.world.biome.IntCache;
import net.minecraft.world.biome.layer.Layer;
import net.minecraft.world.gen.WorldGeneratorType;

public class BiomeSource {
    private Layer noiseBiomes;
    private Layer biomes;
    private BiomeCache cache = new BiomeCache(this);
    private List biomesForSpawnPoint;
    private String generatorOptions = "";

    protected BiomeSource() {
        this.biomesForSpawnPoint = Lists.newArrayList();
        this.biomesForSpawnPoint.add(Biome.FOREST);
        this.biomesForSpawnPoint.add(Biome.PLAINS);
        this.biomesForSpawnPoint.add(Biome.TAIGA);
        this.biomesForSpawnPoint.add(Biome.TAIGA_HILLS);
        this.biomesForSpawnPoint.add(Biome.FOREST_HILLS);
        this.biomesForSpawnPoint.add(Biome.JUNGLE);
        this.biomesForSpawnPoint.add(Biome.JUNGLE_HILLS);
    }

    public BiomeSource(long var1, WorldGeneratorType var3, String var4) {
        this();
        this.generatorOptions = var4;
        Layer[] var5 = Layer.init(var1, var3, var4);
        this.noiseBiomes = var5[0];
        this.biomes = var5[1];
    }

    public BiomeSource(World var1) {
        this(var1.getSeed(), var1.getData().getGeneratorType(), var1.getData().getGeneratorOptions());
    }

    public List getBiomesForSpawnPoint() {
        return this.biomesForSpawnPoint;
    }

    public Biome getBiome(BlockPos var1) {
        return this.getBiome(var1, null);
    }

    public Biome getBiome(BlockPos var1, Biome var2) {
        return this.cache.getBiome(var1.getX(), var1.getZ(), var2);
    }

    public float[] getDownfalls(float[] var1, int var2, int var3, int var4, int var5) {
        IntCache.pop();
        if (var1 == null || var1.length < var4 * var5) {
            var1 = new float[var4 * var5];
        }

        int[] var6 = this.biomes.getArea(var2, var3, var4, var5);

        for (int var7 = 0; var7 < var4 * var5; var7++) {
            try {
                float var8 = Biome.byId(var6[var7], Biome.DEFAULT).getScaledDownfall() / 65536.0F;
                if (var8 > 1.0F) {
                    var8 = 1.0F;
                }

                var1[var7] = var8;
            } catch (Throwable var11) {
                CrashReport var9 = CrashReport.of(var11, "Invalid Biome id");
                CrashReportCategory var10 = var9.addCategory("DownfallBlock");
                var10.add("biome id", var7);
                var10.add("downfalls[] size", var1.length);
                var10.add("x", var2);
                var10.add("z", var3);
                var10.add("w", var4);
                var10.add("h", var5);
                throw new CrashException(var9);
            }
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    public float adjustTemperatureForHeight(float var1, int var2) {
        return var1;
    }

    public Biome[] getNoiseBiomes(Biome[] var1, int var2, int var3, int var4, int var5) {
        IntCache.pop();
        if (var1 == null || var1.length < var4 * var5) {
            var1 = new Biome[var4 * var5];
        }

        int[] var6 = this.noiseBiomes.getArea(var2, var3, var4, var5);

        try {
            for (int var7 = 0; var7 < var4 * var5; var7++) {
                var1[var7] = Biome.byId(var6[var7], Biome.DEFAULT);
            }

            return var1;
        } catch (Throwable var10) {
            CrashReport var8 = CrashReport.of(var10, "Invalid Biome id");
            CrashReportCategory var9 = var8.addCategory("RawBiomeBlock");
            var9.add("biomes[] size", var1.length);
            var9.add("x", var2);
            var9.add("z", var3);
            var9.add("w", var4);
            var9.add("h", var5);
            throw new CrashException(var8);
        }
    }

    public Biome[] getBiomes(Biome[] var1, int var2, int var3, int var4, int var5) {
        return this.getBiomes(var1, var2, var3, var4, var5, true);
    }

    public Biome[] getBiomes(Biome[] var1, int var2, int var3, int var4, int var5, boolean var6) {
        IntCache.pop();
        if (var1 == null || var1.length < var4 * var5) {
            var1 = new Biome[var4 * var5];
        }

        if (var6 && var4 == 16 && var5 == 16 && (var2 & 15) == 0 && (var3 & 15) == 0) {
            Biome[] var9 = this.cache.getBiomes(var2, var3);
            System.arraycopy(var9, 0, var1, 0, var4 * var5);
            return var1;
        }

        int[] var7 = this.biomes.getArea(var2, var3, var4, var5);

        for (int var8 = 0; var8 < var4 * var5; var8++) {
            var1[var8] = Biome.byId(var7[var8], Biome.DEFAULT);
        }

        return var1;
    }

    public boolean isBiomeWithin(int var1, int var2, int var3, List var4) {
        IntCache.pop();
        int var5 = var1 - var3 >> 2;
        int var6 = var2 - var3 >> 2;
        int var7 = var1 + var3 >> 2;
        int var8 = var2 + var3 >> 2;
        int var9 = var7 - var5 + 1;
        int var10 = var8 - var6 + 1;
        int[] var11 = this.noiseBiomes.getArea(var5, var6, var9, var10);

        try {
            for (int var12 = 0; var12 < var9 * var10; var12++) {
                Biome var16 = Biome.byId(var11[var12]);
                if (!var4.contains(var16)) {
                    return false;
                }
            }

            return true;
        } catch (Throwable var15) {
            CrashReport var13 = CrashReport.of(var15, "Invalid Biome id");
            CrashReportCategory var14 = var13.addCategory("Layer");
            var14.add("Layer", this.noiseBiomes.toString());
            var14.add("x", var1);
            var14.add("z", var2);
            var14.add("radius", var3);
            var14.add("allowed", var4);
            throw new CrashException(var13);
        }
    }

    public BlockPos findBiome(int var1, int var2, int var3, List var4, Random var5) {
        IntCache.pop();
        int var6 = var1 - var3 >> 2;
        int var7 = var2 - var3 >> 2;
        int var8 = var1 + var3 >> 2;
        int var9 = var2 + var3 >> 2;
        int var10 = var8 - var6 + 1;
        int var11 = var9 - var7 + 1;
        int[] var12 = this.noiseBiomes.getArea(var6, var7, var10, var11);
        BlockPos var13 = null;
        int var14 = 0;

        for (int var15 = 0; var15 < var10 * var11; var15++) {
            int var16 = var6 + var15 % var10 << 2;
            int var17 = var7 + var15 / var10 << 2;
            Biome var18 = Biome.byId(var12[var15]);
            if (var4.contains(var18) && (var13 == null || var5.nextInt(var14 + 1) == 0)) {
                var13 = new BlockPos(var16, 0, var17);
                var14++;
            }
        }

        return var13;
    }

    public void tick() {
        this.cache.tick();
    }
}

