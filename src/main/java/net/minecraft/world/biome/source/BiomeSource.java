package net.minecraft.world.biome.source;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
    private List<Biome> biomesForSpawnPoint = new ArrayList<>();

    protected BiomeSource() {
        this.biomesForSpawnPoint.add(Biome.FOREST);
        this.biomesForSpawnPoint.add(Biome.PLAINS);
        this.biomesForSpawnPoint.add(Biome.TAIGA);
        this.biomesForSpawnPoint.add(Biome.TAIGA_HILLS);
        this.biomesForSpawnPoint.add(Biome.FOREST_HILLS);
        this.biomesForSpawnPoint.add(Biome.JUNGLE);
        this.biomesForSpawnPoint.add(Biome.JUNGLE_HILLS);
    }

    public BiomeSource(long var1, WorldGeneratorType var3) {
        this();
        Layer[] var4 = Layer.init(var1, var3);
        this.noiseBiomes = var4[0];
        this.biomes = var4[1];
    }

    public BiomeSource(World var1) {
        this(var1.getSeed(), var1.getData().getGeneratorType());
    }

    public List<Biome> getBiomesForSpawnPoint() {
        return this.biomesForSpawnPoint;
    }

    public Biome getBiome(int var1, int var2) {
        return this.cache.getBiome(var1, var2);
    }

    public float[] getDownfalls(float[] var1, int var2, int var3, int var4, int var5) {
        IntCache.next();
        if (var1 == null || var1.length < var4 * var5) {
            var1 = new float[var4 * var5];
        }

        int[] var6 = this.biomes.getArea(var2, var3, var4, var5);

        for (int var7 = 0; var7 < var4 * var5; var7++) {
            float var8 = Biome.BY_ID[var6[var7]].getScaledDownfall() / 65536.0F;
            if (var8 > 1.0F) {
                var8 = 1.0F;
            }

            var1[var7] = var8;
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    public float adjustTemperatureForHeight(float var1, int var2) {
        return var1;
    }

    public float[] getTemperatures(float[] var1, int var2, int var3, int var4, int var5) {
        IntCache.next();
        if (var1 == null || var1.length < var4 * var5) {
            var1 = new float[var4 * var5];
        }

        int[] var6 = this.biomes.getArea(var2, var3, var4, var5);

        for (int var7 = 0; var7 < var4 * var5; var7++) {
            float var8 = Biome.BY_ID[var6[var7]].getScaledTemperature() / 65536.0F;
            if (var8 > 1.0F) {
                var8 = 1.0F;
            }

            var1[var7] = var8;
        }

        return var1;
    }

    public Biome[] getNoiseBiomes(Biome[] var1, int var2, int var3, int var4, int var5) {
        IntCache.next();
        if (var1 == null || var1.length < var4 * var5) {
            var1 = new Biome[var4 * var5];
        }

        int[] var6 = this.noiseBiomes.getArea(var2, var3, var4, var5);

        for (int var7 = 0; var7 < var4 * var5; var7++) {
            var1[var7] = Biome.BY_ID[var6[var7]];
        }

        return var1;
    }

    public Biome[] getBiomes(Biome[] var1, int var2, int var3, int var4, int var5) {
        return this.getBiomes(var1, var2, var3, var4, var5, true);
    }

    public Biome[] getBiomes(Biome[] var1, int var2, int var3, int var4, int var5, boolean var6) {
        IntCache.next();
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
            var1[var8] = Biome.BY_ID[var7[var8]];
        }

        return var1;
    }

    public boolean isBiomeWithin(int var1, int var2, int var3, List<Biome> var4) {
        IntCache.next();
        int var5 = var1 - var3 >> 2;
        int var6 = var2 - var3 >> 2;
        int var7 = var1 + var3 >> 2;
        int var8 = var2 + var3 >> 2;
        int var9 = var7 - var5 + 1;
        int var10 = var8 - var6 + 1;
        int[] var11 = this.noiseBiomes.getArea(var5, var6, var9, var10);

        for (int var12 = 0; var12 < var9 * var10; var12++) {
            Biome var13 = Biome.BY_ID[var11[var12]];
            if (!var4.contains(var13)) {
                return false;
            }
        }

        return true;
    }

    public BlockPos findBiome(int var1, int var2, int var3, List<Biome> var4, Random var5) {
        IntCache.next();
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
            Biome var18 = Biome.BY_ID[var12[var15]];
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

