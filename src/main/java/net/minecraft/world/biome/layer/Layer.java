package net.minecraft.world.biome.layer;

import net.minecraft.class_1786;
import net.minecraft.class_1787;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.class_1784;
import net.minecraft.world.level.LevelGeneratorType;

public abstract class Layer {
    private long field_173;
    protected Layer field_172;
    private long field_174;
    protected long field_175;

    public static Layer[] method_146(long var0, LevelGeneratorType var2) {
        boolean var3 = false;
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
        byte var5 = 4;
        if (var2 == LevelGeneratorType.LARGE_BIOMES) {
            var5 = 6;
        }

        if (var3) {
            var5 = 4;
        }

        Layer var6 = var4;
        var6 = class_84.method_148(1000L, var6, 0);
        var6 = new class_77(100L, var6);
        class_79 var7 = var4;
        var7 = new SetBaseBiomesLayer(200L, var7, var2);
        if (!var3) {
            var7 = class_84.method_148(1000L, var7, 2);
            var7 = new XBiomeLayer(1000L, var7);
        }

        Layer var8 = var6;
        var8 = class_84.method_148(1000L, var8, 2);
        var7 = new AddHillsLayer(1000L, var7, var8);
        var6 = class_84.method_148(1000L, var6, 2);
        var6 = class_84.method_148(1000L, var6, var5);
        var6 = new AddRiverLayer(1L, var6);
        var6 = new class_81(1000L, var6);
        var7 = new class_82(1001L, var7);

        for (int var9 = 0; var9 < var5; var9++) {
            var7 = new class_84(1000 + var9, var7);
            if (var9 == 0) {
                var7 = new class_67(3L, var7);
            }

            if (var9 == 1) {
                var7 = new class_80(1000L, var7);
            }
        }

        var7 = new class_81(1000L, var7);
        var7 = new class_79(100L, var7, var6);
        class_79 var42 = var7;
        class_83 var10 = new class_83(10L, var7);
        var7.method_144(var0);
        var10.method_144(var0);
        return new Layer[]{var7, var10, var42};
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
            try {
                return Biome.byId(var0) != null && Biome.byId(var1) != null ? Biome.byId(var0).method_6421(Biome.byId(var1)) : false;
            } catch (Throwable var5) {
                CrashReport var3 = CrashReport.create(var5, "Comparing biomes");
                CrashReportSection var4 = var3.addElement("Biomes being compared");
                var4.add("Biome A ID", var0);
                var4.add("Biome B ID", var1);
                var4.add("Biome A", new class_1786(var0));
                var4.add("Biome B", new class_1787(var1));
                throw new CrashException(var3);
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

