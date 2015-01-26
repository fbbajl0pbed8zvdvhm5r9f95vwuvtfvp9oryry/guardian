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
    private List<Biome> biomesForSpawnPoint;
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

    public BiomeSource(long l, WorldGeneratorType worldGeneratorType, String string) {
        this();
        this.generatorOptions = string;
        Layer[] layers = Layer.init(l, worldGeneratorType, string);
        this.noiseBiomes = layers[0];
        this.biomes = layers[1];
    }

    public BiomeSource(World world) {
        this(world.getSeed(), world.getData().getGeneratorType(), world.getData().getGeneratorOptions());
    }

    public List<Biome> getBiomesForSpawnPoint() {
        return this.biomesForSpawnPoint;
    }

    public Biome getBiome(BlockPos blockPos) {
        return this.getBiome(blockPos, null);
    }

    public Biome getBiome(BlockPos blockPos, Biome biome) {
        return this.cache.getBiome(blockPos.getX(), blockPos.getZ(), biome);
    }

    public float[] getDownfalls(float[] fs, int i, int j, int k, int l) {
        IntCache.pop();
        if (fs == null || fs.length < k * l) {
            fs = new float[k * l];
        }

        int[] is = this.biomes.getArea(i, j, k, l);

        for (int m = 0; m < k * l; m++) {
            try {
                float f = Biome.byId(is[m], Biome.DEFAULT).getScaledDownfall() / 65536.0F;
                if (f > 1.0F) {
                    f = 1.0F;
                }

                fs[m] = f;
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.of(throwable, "Invalid Biome id");
                CrashReportCategory crashReportCategory = crashReport.addCategory("DownfallBlock");
                crashReportCategory.add("biome id", m);
                crashReportCategory.add("downfalls[] size", fs.length);
                crashReportCategory.add("x", i);
                crashReportCategory.add("z", j);
                crashReportCategory.add("w", k);
                crashReportCategory.add("h", l);
                throw new CrashException(crashReport);
            }
        }

        return fs;
    }

    @Environment(EnvType.CLIENT)
    public float adjustTemperatureForHeight(float f, int i) {
        return f;
    }

    public Biome[] getNoiseBiomes(Biome[] biomes, int i, int j, int k, int l) {
        IntCache.pop();
        if (biomes == null || biomes.length < k * l) {
            biomes = new Biome[k * l];
        }

        int[] is = this.noiseBiomes.getArea(i, j, k, l);

        try {
            for (int m = 0; m < k * l; m++) {
                biomes[m] = Biome.byId(is[m], Biome.DEFAULT);
            }

            return biomes;
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, "Invalid Biome id");
            CrashReportCategory crashReportCategory = crashReport.addCategory("RawBiomeBlock");
            crashReportCategory.add("biomes[] size", biomes.length);
            crashReportCategory.add("x", i);
            crashReportCategory.add("z", j);
            crashReportCategory.add("w", k);
            crashReportCategory.add("h", l);
            throw new CrashException(crashReport);
        }
    }

    public Biome[] getBiomes(Biome[] biomes, int i, int j, int k, int l) {
        return this.getBiomes(biomes, i, j, k, l, true);
    }

    public Biome[] getBiomes(Biome[] biomes, int i, int j, int k, int l, boolean bl) {
        IntCache.pop();
        if (biomes == null || biomes.length < k * l) {
            biomes = new Biome[k * l];
        }

        if (bl && k == 16 && l == 16 && (i & 15) == 0 && (j & 15) == 0) {
            Biome[] biomes2 = this.cache.getBiomes(i, j);
            System.arraycopy(biomes2, 0, biomes, 0, k * l);
            return biomes;
        }

        int[] is = this.biomes.getArea(i, j, k, l);

        for (int m = 0; m < k * l; m++) {
            biomes[m] = Biome.byId(is[m], Biome.DEFAULT);
        }

        return biomes;
    }

    public boolean isBiomeWithin(int i, int j, int k, List<Biome> list) {
        IntCache.pop();
        int l = i - k >> 2;
        int m = j - k >> 2;
        int n = i + k >> 2;
        int o = j + k >> 2;
        int p = n - l + 1;
        int q = o - m + 1;
        int[] is = this.noiseBiomes.getArea(l, m, p, q);

        try {
            for (int r = 0; r < p * q; r++) {
                Biome biome = Biome.byId(is[r]);
                if (!list.contains(biome)) {
                    return false;
                }
            }

            return true;
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, "Invalid Biome id");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Layer");
            crashReportCategory.add("Layer", this.noiseBiomes.toString());
            crashReportCategory.add("x", i);
            crashReportCategory.add("z", j);
            crashReportCategory.add("radius", k);
            crashReportCategory.add("allowed", list);
            throw new CrashException(crashReport);
        }
    }

    public BlockPos findBiome(int i, int j, int k, List<Biome> list, Random random) {
        IntCache.pop();
        int l = i - k >> 2;
        int m = j - k >> 2;
        int n = i + k >> 2;
        int o = j + k >> 2;
        int p = n - l + 1;
        int q = o - m + 1;
        int[] is = this.noiseBiomes.getArea(l, m, p, q);
        BlockPos blockPos = null;
        int r = 0;

        for (int s = 0; s < p * q; s++) {
            int t = l + s % p << 2;
            int u = m + s / p << 2;
            Biome biome = Biome.byId(is[s]);
            if (list.contains(biome) && (blockPos == null || random.nextInt(r + 1) == 0)) {
                blockPos = new BlockPos(t, 0, u);
                r++;
            }
        }

        return blockPos;
    }

    public void tick() {
        this.cache.tick();
    }
}

