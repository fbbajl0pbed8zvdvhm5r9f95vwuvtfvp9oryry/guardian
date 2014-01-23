public class ari {
    public static arj a(ea var0) {
        int var1 = var0.f("xPos");
        int var2 = var0.f("zPos");
        arj var3 = new arj(var1, var2);
        var3.g = var0.k("Blocks");
        var3.f = new ard(var0.k("Data"), 7);
        var3.e = new ard(var0.k("SkyLight"), 7);
        var3.d = new ard(var0.k("BlockLight"), 7);
        var3.c = var0.k("HeightMap");
        var3.b = var0.n("TerrainPopulated");
        var3.h = var0.c("Entities", 10);
        var3.i = var0.c("TileEntities", 10);
        var3.j = var0.c("TileTicks", 10);

        try {
            var3.a = var0.g("LastUpdate");
        } catch (ClassCastException var5) {
            var3.a = var0.f("LastUpdate");
        }

        return var3;
    }

    public static void a(arj var0, ea var1, aim var2) {
        var1.a("xPos", var0.k);
        var1.a("zPos", var0.l);
        var1.a("LastUpdate", var0.a);
        int[] var3 = new int[var0.c.length];

        for (int var4 = 0; var4 < var0.c.length; var4++) {
            var3[var4] = var0.c[var4];
        }

        var1.a("HeightMap", var3);
        var1.a("TerrainPopulated", var0.b);
        ei var16 = new ei();

        for (int var5 = 0; var5 < 8; var5++) {
            boolean var6 = true;

            for (int var7 = 0; var7 < 16 && var6; var7++) {
                for (int var8 = 0; var8 < 16 && var6; var8++) {
                    for (int var9 = 0; var9 < 16; var9++) {
                        int var10 = var7 << 11 | var9 << 7 | var8 + (var5 << 4);
                        byte var11 = var0.g[var10];
                        if (var11 != 0) {
                            var6 = false;
                            break;
                        }
                    }
                }
            }

            if (!var6) {
                byte[] var19 = new byte[4096];
                aqx var21 = new aqx(var19.length, 4);
                aqx var22 = new aqx(var19.length, 4);
                aqx var23 = new aqx(var19.length, 4);

                for (int var24 = 0; var24 < 16; var24++) {
                    for (int var12 = 0; var12 < 16; var12++) {
                        for (int var13 = 0; var13 < 16; var13++) {
                            int var14 = var24 << 11 | var13 << 7 | var12 + (var5 << 4);
                            byte var15 = var0.g[var14];
                            var19[var12 << 8 | var13 << 4 | var24] = (byte)(var15 & 0xFF);
                            var21.a(var24, var12, var13, var0.f.a(var24, var12 + (var5 << 4), var13));
                            var22.a(var24, var12, var13, var0.e.a(var24, var12 + (var5 << 4), var13));
                            var23.a(var24, var12, var13, var0.d.a(var24, var12 + (var5 << 4), var13));
                        }
                    }
                }

                ea var25 = new ea();
                var25.a("Y", (byte)(var5 & 0xFF));
                var25.a("Blocks", var19);
                var25.a("Data", var21.b());
                var25.a("SkyLight", var22.b());
                var25.a("BlockLight", var23.b());
                var16.a(var25);
            }
        }

        var1.a("Sections", var16);
        byte[] var17 = new byte[256];

        for (int var18 = 0; var18 < 16; var18++) {
            for (int var20 = 0; var20 < 16; var20++) {
                var17[var20 << 4 | var18] = (byte)(var2.a(new cw(var0.k << 4 | var18, 0, var0.l << 4 | var20), aif.ac).az & 0xFF);
            }
        }

        var1.a("Biomes", var17);
        var1.a("Entities", var0.h);
        var1.a("TileEntities", var0.i);
        if (var0.j != null) {
            var1.a("TileTicks", var0.j);
        }
    }
}

