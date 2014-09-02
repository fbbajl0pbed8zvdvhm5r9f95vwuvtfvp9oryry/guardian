package net.minecraft.world.biome.layer;

import net.minecraft.class_2254;
import net.minecraft.class_4703;
import net.minecraft.class_4704;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.class_1784;
import net.minecraft.world.gen.CustomizedWorldProperties;
import net.minecraft.world.level.LevelGeneratorType;

public abstract class Layer {
    private long field_173;
    protected Layer field_172;
    private long field_174;
    protected long field_175;

    public static Layer[] init(long var0, LevelGeneratorType var2, String var3) {
        Layer var4 = new class_74(1L);
        var4 = new class_71(2000L, var4);
        var4 = new class_67(1L, var4);
        var4 = new class_84(2001L, var4);
        var4 = new class_67(2L, var4);
        var4 = new class_67(50L, var4);
        var4 = new class_67(70L, var4);
        var4 = new class_1788(2L, var4);
        var4 = new class_69(2L, var4);
        var4 = new class_67(3L, var4);
        var4 = new EdgeLayer(2L, var4, class_1784.COOL_WARM);
        var4 = new EdgeLayer(2L, var4, class_1784.HEAT_ICE);
        var4 = new EdgeLayer(3L, var4, class_1784.SPECIAL);
        var4 = new class_84(2002L, var4);
        var4 = new class_84(2003L, var4);
        var4 = new class_67(4L, var4);
        var4 = new MushroomIslandLayer(5L, var4);
        var4 = new class_1781(4L, var4);
        var4 = class_84.method_148(1000L, var4, 0);
        CustomizedWorldProperties var5 = null;
        int var6 = 4;
        int var7 = var6;
        if (var2 == LevelGeneratorType.CUSTOMIZED && var3.length() > 0) {
            var5 = class_2254.method_9186(var3).method_9187();
            var6 = var5.biomeSize;
            var7 = var5.riverSize;
        }

        if (var2 == LevelGeneratorType.LARGE_BIOMES) {
            var6 = 6;
        }

        Layer var8 = var4;
        var8 = class_84.method_148(1000L, var8, 0);
        var8 = new class_77(100L, var8);
        class_79 var9 = var4;
        var9 = new SetBaseBiomesLayer(200L, var9, var2, var3);
        var9 = class_84.method_148(1000L, var9, 2);
        var9 = new XBiomeLayer(1000L, var9);
        Layer var10 = var8;
        var10 = class_84.method_148(1000L, var10, 2);
        var9 = new AddHillsLayer(1000L, var9, var10);
        var8 = class_84.method_148(1000L, var8, 2);
        var8 = class_84.method_148(1000L, var8, var7);
        var8 = new AddRiverLayer(1L, var8);
        var8 = new class_81(1000L, var8);
        var9 = new class_82(1001L, var9);

        for (int var11 = 0; var11 < var6; var11++) {
            var9 = new class_84(1000 + var11, var9);
            if (var11 == 0) {
                var9 = new class_67(3L, var9);
            }

            if (var11 == 1 || var6 == 1) {
                var9 = new class_80(1000L, var9);
            }
        }

        var9 = new class_81(1000L, var9);
        var9 = new class_79(100L, var9, var8);
        class_79 var46 = var9;
        class_83 var12 = new class_83(10L, var9);
        var9.method_144(var0);
        var12.method_144(var0);
        return new Layer[]{var9, var12, var46};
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

    protected static boolean compareBiomes(int var0, int var1) {
        if (var0 == var1) {
            return true;
        }

        if (var0 != Biome.MESA_PLATEAU_F.id && var0 != Biome.MESA_PLATEAU.id) {
            Biome var2 = Biome.byId(var0);
            Biome var3 = Biome.byId(var1);

            try {
                return var2 != null && var3 != null ? var2.method_6421(var3) : false;
            } catch (Throwable var7) {
                CrashReport var5 = CrashReport.create(var7, "Comparing biomes");
                CrashReportSection var6 = var5.addElement("Biomes being compared");
                var6.add("Biome A ID", var0);
                var6.add("Biome B ID", var1);
                var6.add("Biome A", new class_4703(var2));
                var6.add("Biome B", new class_4704(var3));
                throw new CrashException(var5);
            }
        } else {
            return var1 == Biome.MESA_PLATEAU_F.id || var1 == Biome.MESA_PLATEAU.id;
        }
    }

    protected static boolean isOcean(int var0) {
        return var0 == Biome.OCEAN.id || var0 == Biome.DEEP_OCEAN.id || var0 == Biome.FROZEN_OCEAN.id;
    }

    protected int getRandomBiome(int... var1) {
        return var1[this.nextInt(var1.length)];
    }

    protected int method_6598(int var1, int var2, int var3, int var4) {
        if (var2 == var3 && var3 == var4) {
            return var2;
        } else if (var1 == var2 && var1 == var3) {
            return var1;
        } else if (var1 == var2 && var1 == var4) {
            return var1;
        } else if (var1 == var3 && var1 == var4) {
            return var1;
        } else if (var1 == var2 && var3 != var4) {
            return var1;
        } else if (var1 == var3 && var2 != var4) {
            return var1;
        } else if (var1 == var4 && var2 != var3) {
            return var1;
        } else if (var2 == var3 && var1 != var4) {
            return var2;
        } else if (var2 == var4 && var1 != var3) {
            return var2;
        } else {
            return var3 == var4 && var1 != var2 ? var3 : this.getRandomBiome(var1, var2, var3, var4);
        }
    }
}

