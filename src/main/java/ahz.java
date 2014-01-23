import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Random;

public final class ahz {
    private Map a = Maps.newHashMap();

    protected static cw a(ahn var0, int var1, int var2) {
        aqz var3 = var0.b(var1, var2);
        int var4 = var1 * 16 + var0.r.nextInt(16);
        int var5 = var2 * 16 + var0.r.nextInt(16);
        int var6 = var0.r.nextInt(var3 == null ? var0.U() : var3.g() + 16 - 1);
        return new cw(var4, var6, var5);
    }

    public int a(nm var1, boolean var2, boolean var3, boolean var4) {
        if (!var2 && !var3) {
            return 0;
        }

        this.a.clear();

        for (int var5 = 0; var5 < var1.i.size(); var5++) {
            zh var6 = (zh)var1.i.get(var5);
            int var7 = py.c(var6.s / 16.0);
            int var8 = py.c(var6.u / 16.0);
            byte var9 = 8;

            for (int var10 = -var9; var10 <= var9; var10++) {
                for (int var11 = -var9; var11 <= var9; var11++) {
                    boolean var12 = var10 == -var9 || var10 == var9 || var11 == -var9 || var11 == var9;
                    ahg var13 = new ahg(var10 + var7, var11 + var8);
                    if (!var12) {
                        this.a.put(var13, false);
                    } else if (!this.a.containsKey(var13)) {
                        this.a.put(var13, true);
                    }
                }
            }
        }

        int var32 = 0;
        cw var33 = var1.L();

        for (st var37 : st.values()) {
            if ((!var37.d() || var3) && (var37.d() || var2) && (!var37.e() || var4) && var1.a(var37.a()) <= var37.b() * this.a.size() / 256) {
                label128:
                for (ahg var39 : this.a.keySet()) {
                    if (!(Boolean)this.a.get(var39)) {
                        cw var40 = a(var1, var39.a, var39.b);
                        int var14 = var40.n();
                        int var15 = var40.o();
                        int var16 = var40.p();
                        if (!var1.c(new cw(var14, var15, var16)).r() && var1.c(new cw(var14, var15, var16)).o() == var37.c()) {
                            int var17 = 0;

                            for (int var18 = 0; var18 < 3; var18++) {
                                int var19 = var14;
                                int var20 = var15;
                                int var21 = var16;
                                byte var22 = 6;
                                aii var23 = null;
                                su var24 = null;

                                for (int var25 = 0; var25 < 4; var25++) {
                                    var19 += var1.r.nextInt(var22) - var1.r.nextInt(var22);
                                    var20 += var1.r.nextInt(1) - var1.r.nextInt(1);
                                    var21 += var1.r.nextInt(var22) - var1.r.nextInt(var22);
                                    if (a(var37, var1, new cw(var19, var20, var21))) {
                                        float var26 = var19 + 0.5F;
                                        float var27 = var20;
                                        float var28 = var21 + 0.5F;
                                        if (var1.a(var26, var27, var28, 24.0) == null) {
                                            double var29 = var33.c(var26, var27, var28);
                                            if (!(var29 < 576.0)) {
                                                if (var23 == null) {
                                                    var23 = var1.a(var37, new cw(var19, var20, var21));
                                                    if (var23 == null) {
                                                        break;
                                                    }
                                                }

                                                try {
                                                    var41 = (ss)var23.b.getConstructor(ahn.class).newInstance(var1);
                                                } catch (Exception var31) {
                                                    var31.printStackTrace();
                                                    return var32;
                                                }

                                                var41.b(var26, var27, var28, var1.r.nextFloat() * 360.0F, 0.0F);
                                                if (var41.bz()) {
                                                    var17++;
                                                    var1.d(var41);
                                                    var24 = var41.a(var24);
                                                    if (var17 >= var41.bC()) {
                                                        continue label128;
                                                    }
                                                }

                                                var32 += var17;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return var32;
    }

    public static boolean a(st var0, ahn var1, cw var2) {
        aju var3 = var1.c(var2);
        if (var0.c() == ayc.h) {
            return var3.o().d() && var1.c(var2.b()).o().d() && !var1.c(var2.a()).r();
        }

        cw var4 = var2.b();
        return !ahn.a(var1, var4) ? false : var1.c(var4) != ajz.h && !var3.r() && !var3.o().d() && !var1.c(var2.a()).r();
    }

    public static void a(ahn var0, aif var1, int var2, int var3, int var4, int var5, Random var6) {
        List var7 = var1.a(st.b);
        if (!var7.isEmpty()) {
            while (var6.nextFloat() < var1.g()) {
                aii var8 = (aii)qm.a(var0.r, var7);
                su var9 = null;
                int var10 = var8.c + var6.nextInt(1 + var8.d - var8.c);
                int var11 = var2 + var6.nextInt(var4);
                int var12 = var3 + var6.nextInt(var5);
                int var13 = var11;
                int var14 = var12;

                for (int var15 = 0; var15 < var10; var15++) {
                    boolean var16 = false;

                    for (int var17 = 0; !var16 && var17 < 4; var17++) {
                        int var18 = var0.q(new cw(var11, 0, var12)).o();
                        if (a(st.b, var0, new cw(var11, var18, var12))) {
                            float var19 = var11 + 0.5F;
                            float var20 = var18;
                            float var21 = var12 + 0.5F;

                            ss var22;
                            try {
                                var22 = (ss)var8.b.getConstructor(ahn.class).newInstance(var0);
                            } catch (Exception var24) {
                                var24.printStackTrace();
                                continue;
                            }

                            var22.b(var19, var20, var21, var6.nextFloat() * 360.0F, 0.0F);
                            var0.d(var22);
                            var9 = var22.a(var9);
                            var16 = true;
                        }

                        var11 += var6.nextInt(5) - var6.nextInt(5);

                        for (var12 += var6.nextInt(5) - var6.nextInt(5);
                            var11 < var2 || var11 >= var2 + var4 || var12 < var3 || var12 >= var3 + var4;
                            var12 = var14 + var6.nextInt(5) - var6.nextInt(5)
                        ) {
                            var11 = var13 + var6.nextInt(5) - var6.nextInt(5);
                        }
                    }
                }
            }
        }
    }
}

