package net.minecraft.world;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.collection.IntArrayCache;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeCache;
import net.minecraft.world.biome.layer.Layer;
import net.minecraft.world.level.LevelGeneratorType;

public class LayeredBiomeSource {
    private Layer layer;
    private Layer field_4714;
    private BiomeCache field_4715 = new BiomeCache(this);
    private List biomes;
    private String field_9239 = "";

    protected LayeredBiomeSource() {
        this.biomes = Lists.newArrayList();
        this.biomes.add(Biome.FOREST);
        this.biomes.add(Biome.PLAINS);
        this.biomes.add(Biome.TAIGA);
        this.biomes.add(Biome.TAIGA_HILLS);
        this.biomes.add(Biome.FOREST_HILLS);
        this.biomes.add(Biome.JUNGLE);
        this.biomes.add(Biome.JUNGLE_HILLS);
    }

    public LayeredBiomeSource(long var1, LevelGeneratorType var3, String var4) {
        this();
        this.field_9239 = var4;
        Layer[] var5 = Layer.init(var1, var3, var4);
        this.layer = var5[0];
        this.field_4714 = var5[1];
    }

    public LayeredBiomeSource(World var1) {
        this(var1.getSeed(), var1.getLevelProperties().getGeneratorType(), var1.getLevelProperties().getGeneratorOptions());
    }

    public List getBiomes() {
        return this.biomes;
    }

    public Biome getBiomeAt(BlockPos var1) {
        return this.getBiomeAt(var1, null);
    }

    public Biome getBiomeAt(BlockPos var1, Biome var2) {
        return this.field_4715.method_3843(var1.getX(), var1.getZ(), var2);
    }

    public float[] method_3856(float[] var1, int var2, int var3, int var4, int var5) {
        IntArrayCache.clear();
        if (var1 == null || var1.length < var4 * var5) {
            var1 = new float[var4 * var5];
        }

        int[] var6 = this.field_4714.method_143(var2, var3, var4, var5);

        for (int var7 = 0; var7 < var4 * var5; var7++) {
            try {
                float var8 = Biome.getBiomeById(var6[var7], Biome.DEFAULT).getDownfall() / 65536.0F;
                if (var8 > 1.0F) {
                    var8 = 1.0F;
                }

                var1[var7] = var8;
            } catch (Throwable var11) {
                CrashReport var9 = CrashReport.create(var11, "Invalid Biome id");
                CrashReportSection var10 = var9.addElement("DownfallBlock");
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
    public float method_3852(float var1, int var2) {
        return var1;
    }

    public Biome[] method_3857(Biome[] var1, int var2, int var3, int var4, int var5) {
        IntArrayCache.clear();
        if (var1 == null || var1.length < var4 * var5) {
            var1 = new Biome[var4 * var5];
        }

        int[] var6 = this.layer.method_143(var2, var3, var4, var5);

        try {
            for (int var7 = 0; var7 < var4 * var5; var7++) {
                var1[var7] = Biome.getBiomeById(var6[var7], Biome.DEFAULT);
            }

            return var1;
        } catch (Throwable var10) {
            CrashReport var8 = CrashReport.create(var10, "Invalid Biome id");
            CrashReportSection var9 = var8.addElement("RawBiomeBlock");
            var9.add("biomes[] size", var1.length);
            var9.add("x", var2);
            var9.add("z", var3);
            var9.add("w", var4);
            var9.add("h", var5);
            throw new CrashException(var8);
        }
    }

    public Biome[] method_3861(Biome[] var1, int var2, int var3, int var4, int var5) {
        return this.method_3858(var1, var2, var3, var4, var5, true);
    }

    public Biome[] method_3858(Biome[] var1, int var2, int var3, int var4, int var5, boolean var6) {
        IntArrayCache.clear();
        if (var1 == null || var1.length < var4 * var5) {
            var1 = new Biome[var4 * var5];
        }

        if (var6 && var4 == 16 && var5 == 16 && (var2 & 15) == 0 && (var3 & 15) == 0) {
            Biome[] var9 = this.field_4715.method_3844(var2, var3);
            System.arraycopy(var9, 0, var1, 0, var4 * var5);
            return var1;
        }

        int[] var7 = this.field_4714.method_143(var2, var3, var4, var5);

        for (int var8 = 0; var8 < var4 * var5; var8++) {
            var1[var8] = Biome.getBiomeById(var7[var8], Biome.DEFAULT);
        }

        return var1;
    }

    public boolean isValid(int var1, int var2, int var3, List var4) {
        IntArrayCache.clear();
        int var5 = var1 - var3 >> 2;
        int var6 = var2 - var3 >> 2;
        int var7 = var1 + var3 >> 2;
        int var8 = var2 + var3 >> 2;
        int var9 = var7 - var5 + 1;
        int var10 = var8 - var6 + 1;
        int[] var11 = this.layer.method_143(var5, var6, var9, var10);

        try {
            for (int var12 = 0; var12 < var9 * var10; var12++) {
                Biome var16 = Biome.byId(var11[var12]);
                if (!var4.contains(var16)) {
                    return false;
                }
            }

            return true;
        } catch (Throwable var15) {
            CrashReport var13 = CrashReport.create(var15, "Invalid Biome id");
            CrashReportSection var14 = var13.addElement("Layer");
            var14.add("Layer", this.layer.toString());
            var14.add("x", var1);
            var14.add("z", var2);
            var14.add("radius", var3);
            var14.add("allowed", var4);
            throw new CrashException(var13);
        }
    }

    public BlockPos method_3855(int var1, int var2, int var3, List var4, Random var5) {
        IntArrayCache.clear();
        int var6 = var1 - var3 >> 2;
        int var7 = var2 - var3 >> 2;
        int var8 = var1 + var3 >> 2;
        int var9 = var2 + var3 >> 2;
        int var10 = var8 - var6 + 1;
        int var11 = var9 - var7 + 1;
        int[] var12 = this.layer.method_143(var6, var7, var10, var11);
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

    public void method_3859() {
        this.field_4715.method_3840();
    }
}

