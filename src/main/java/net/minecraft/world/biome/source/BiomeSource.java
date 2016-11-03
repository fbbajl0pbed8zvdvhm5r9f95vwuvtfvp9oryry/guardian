package net.minecraft.world.biome.source;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldData;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeCache;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.IntCache;
import net.minecraft.world.biome.layer.Layer;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.chunk.OverworldGeneratorOptions;

public class BiomeSource {
    private OverworldGeneratorOptions options;
    private Layer noiseBiomes;
    private Layer biomes;
    private final BiomeCache cache = new BiomeCache(this);
    private final List<Biome> biomesForSpawnPoint = Lists.newArrayList(
        Biomes.FOREST, Biomes.PLAINS, Biomes.TAIGA, Biomes.TAIGA_HILLS, Biomes.FOREST_HILLS, Biomes.JUNGLE, Biomes.JUNGLE_HILLS
    );

    protected BiomeSource() {
    }

    private BiomeSource(long l, WorldGeneratorType worldGeneratorType, String string) {
        this();
        if (worldGeneratorType == WorldGeneratorType.CUSTOMIZED && !string.isEmpty()) {
            this.options = OverworldGeneratorOptions.Builder.fromJson(string).build();
        }

        Layer[] layers = Layer.init(l, worldGeneratorType, this.options);
        this.noiseBiomes = layers[0];
        this.biomes = layers[1];
    }

    public BiomeSource(WorldData worldData) {
        this(worldData.getSeed(), worldData.getGeneratorType(), worldData.getGeneratorOptions());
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
                biomes[m] = Biome.byId(is[m], Biomes.DEFAULT);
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

    public Biome[] getBiomes(@Nullable Biome[] biomes, int i, int j, int k, int l) {
        return this.getBiomes(biomes, i, j, k, l, true);
    }

    public Biome[] getBiomes(@Nullable Biome[] biomes, int i, int j, int k, int l, boolean bl) {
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
            biomes[m] = Biome.byId(is[m], Biomes.DEFAULT);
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

    @Nullable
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

    public boolean isFixed() {
        return this.options != null && this.options.fixedBiome >= 0;
    }

    public Biome getFixedBiome() {
        return this.options != null && this.options.fixedBiome >= 0 ? Biome.get(this.options.fixedBiome) : null;
    }
}

