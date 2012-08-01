package net.minecraft.world.biome.layer;

import net.minecraft.world.level.LevelGeneratorType;

public abstract class Layer {
    private long field_173;
    protected Layer field_172;
    private long field_174;
    private long field_175;

    public static Layer[] method_146(long var0, LevelGeneratorType var2) {
        class_74 var3 = new class_74(1L);
        class_71 var9 = new class_71(2000L, var3);
        class_67 var10 = new class_67(1L, var9);
        class_84 var11 = new class_84(2001L, var10);
        class_67 var12 = new class_67(2L, var11);
        class_69 var13 = new class_69(2L, var12);
        class_84 var14 = new class_84(2002L, var13);
        class_67 var15 = new class_67(3L, var14);
        class_84 var16 = new class_84(2003L, var15);
        class_67 var17 = new class_67(4L, var16);
        MushroomIslandLayer var18 = new MushroomIslandLayer(5L, var17);
        byte var4 = 4;
        if (var2 == LevelGeneratorType.LARGE_BIOMES) {
            var4 = 6;
        }

        Layer var5 = var18;
        var5 = class_84.method_148(1000L, var5, 0);
        var5 = new class_77(100L, var5);
        var5 = class_84.method_148(1000L, var5, var4 + 2);
        var5 = new AddRiverLayer(1L, var5);
        var5 = new class_81(1000L, var5);
        class_79 var6 = var18;
        var6 = class_84.method_148(1000L, var6, 0);
        var6 = new SetBaseBiomesLayer(200L, var6, var2);
        var6 = class_84.method_148(1000L, var6, 2);
        var6 = new AddHillsLayer(1000L, var6);

        for (int var7 = 0; var7 < var4; var7++) {
            var6 = new class_84(1000 + var7, var6);
            if (var7 == 0) {
                var6 = new class_67(3L, var6);
            }

            if (var7 == 1) {
                var6 = new class_80(1000L, var6);
            }

            if (var7 == 1) {
                var6 = new class_82(1000L, var6);
            }
        }

        var6 = new class_81(1000L, var6);
        var6 = new class_79(100L, var6, var5);
        class_79 var30 = var6;
        class_83 var8 = new class_83(10L, var6);
        var6.method_144(var0);
        var8.method_144(var0);
        return new Layer[]{var6, var8, var30};
    }

    public Layer(long var1) {
        this.field_175 = var1;
        this.field_175 = this.field_175 * (this.field_175 * 6364136223846793005L + 1442695040888963407L);
        this.field_175 += var1;
        this.field_175 = this.field_175 * (this.field_175 * 6364136223846793005L + 1442695040888963407L);
        this.field_175 += var1;
        this.field_175 = this.field_175 * (this.field_175 * 6364136223846793005L + 1442695040888963407L);
        this.field_175 += var1;
    }

    public void method_144(long var1) {
        this.field_173 = var1;
        if (this.field_172 != null) {
            this.field_172.method_144(var1);
        }

        this.field_173 = this.field_173 * (this.field_173 * 6364136223846793005L + 1442695040888963407L);
        this.field_173 = this.field_173 + this.field_175;
        this.field_173 = this.field_173 * (this.field_173 * 6364136223846793005L + 1442695040888963407L);
        this.field_173 = this.field_173 + this.field_175;
        this.field_173 = this.field_173 * (this.field_173 * 6364136223846793005L + 1442695040888963407L);
        this.field_173 = this.field_173 + this.field_175;
    }

    public void method_145(long var1, long var3) {
        this.field_174 = this.field_173;
        this.field_174 = this.field_174 * (this.field_174 * 6364136223846793005L + 1442695040888963407L);
        this.field_174 += var1;
        this.field_174 = this.field_174 * (this.field_174 * 6364136223846793005L + 1442695040888963407L);
        this.field_174 += var3;
        this.field_174 = this.field_174 * (this.field_174 * 6364136223846793005L + 1442695040888963407L);
        this.field_174 += var1;
        this.field_174 = this.field_174 * (this.field_174 * 6364136223846793005L + 1442695040888963407L);
        this.field_174 += var3;
    }

    protected int nextInt(int var1) {
        int var2 = (int)((this.field_174 >> 24) % var1);
        if (var2 < 0) {
            var2 += var1;
        }

        this.field_174 = this.field_174 * (this.field_174 * 6364136223846793005L + 1442695040888963407L);
        this.field_174 = this.field_174 + this.field_173;
        return var2;
    }

    public abstract int[] method_143(int i, int j, int k, int l);
}

