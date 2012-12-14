package net.minecraft.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.collection.IntArrayCache;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeCache;
import net.minecraft.world.biome.layer.Layer;
import net.minecraft.world.level.LevelGeneratorType;

public class LayeredBiomeSource {
    private Layer layer;
    private Layer field_4714;
    private BiomeCache field_4715 = new BiomeCache(this);
    private List biomes = new ArrayList();

    protected LayeredBiomeSource() {
        this.biomes.add(Biome.FOREST);
        this.biomes.add(Biome.PLAINS);
        this.biomes.add(Biome.TAIGA);
        this.biomes.add(Biome.TAIGA_HILLS);
        this.biomes.add(Biome.FOREST_HILLS);
        this.biomes.add(Biome.JUNGLE);
        this.biomes.add(Biome.JUNGLE_HILLS);
    }

    public LayeredBiomeSource(long var1, LevelGeneratorType var3) {
        this();
        Layer[] var4 = Layer.method_146(var1, var3);
        this.layer = var4[0];
        this.field_4714 = var4[1];
    }

    public LayeredBiomeSource(World var1) {
        this(var1.getSeed(), var1.getLevelProperties().getGeneratorType());
    }

    public List getBiomes() {
        return this.biomes;
    }

    public Biome method_3853(int var1, int var2) {
        return this.field_4715.method_3843(var1, var2);
    }

    public float[] method_3856(float[] var1, int var2, int var3, int var4, int var5) {
        IntArrayCache.clear();
        if (var1 == null || var1.length < var4 * var5) {
            var1 = new float[var4 * var5];
        }

        int[] var6 = this.field_4714.method_143(var2, var3, var4, var5);

        for (int var7 = 0; var7 < var4 * var5; var7++) {
            float var8 = Biome.BIOMES[var6[var7]].getDownfall() / 65536.0F;
            if (var8 > 1.0F) {
                var8 = 1.0F;
            }

            var1[var7] = var8;
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    public float method_3852(float var1, int var2) {
        return var1;
    }

    public float[] method_3860(float[] var1, int var2, int var3, int var4, int var5) {
        IntArrayCache.clear();
        if (var1 == null || var1.length < var4 * var5) {
            var1 = new float[var4 * var5];
        }

        int[] var6 = this.field_4714.method_143(var2, var3, var4, var5);

        for (int var7 = 0; var7 < var4 * var5; var7++) {
            float var8 = Biome.BIOMES[var6[var7]].method_3834() / 65536.0F;
            if (var8 > 1.0F) {
                var8 = 1.0F;
            }

            var1[var7] = var8;
        }

        return var1;
    }

    public Biome[] method_3857(Biome[] var1, int var2, int var3, int var4, int var5) {
        IntArrayCache.clear();
        if (var1 == null || var1.length < var4 * var5) {
            var1 = new Biome[var4 * var5];
        }

        int[] var6 = this.layer.method_143(var2, var3, var4, var5);

        for (int var7 = 0; var7 < var4 * var5; var7++) {
            var1[var7] = Biome.BIOMES[var6[var7]];
        }

        return var1;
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
            var1[var8] = Biome.BIOMES[var7[var8]];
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

        for (int var12 = 0; var12 < var9 * var10; var12++) {
            Biome var13 = Biome.BIOMES[var11[var12]];
            if (!var4.contains(var13)) {
                return false;
            }
        }

        return true;
    }

    public Vec3i method_3855(int var1, int var2, int var3, List var4, Random var5) {
        IntArrayCache.clear();
        int var6 = var1 - var3 >> 2;
        int var7 = var2 - var3 >> 2;
        int var8 = var1 + var3 >> 2;
        int var9 = var2 + var3 >> 2;
        int var10 = var8 - var6 + 1;
        int var11 = var9 - var7 + 1;
        int[] var12 = this.layer.method_143(var6, var7, var10, var11);
        Vec3i var13 = null;
        int var14 = 0;

        for (int var15 = 0; var15 < var10 * var11; var15++) {
            int var16 = var6 + var15 % var10 << 2;
            int var17 = var7 + var15 / var10 << 2;
            Biome var18 = Biome.BIOMES[var12[var15]];
            if (var4.contains(var18) && (var13 == null || var5.nextInt(var14 + 1) == 0)) {
                var13 = new Vec3i(var16, 0, var17);
                var14++;
            }
        }

        return var13;
    }

    public void method_3859() {
        this.field_4715.method_3840();
    }
}

