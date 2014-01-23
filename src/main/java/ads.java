import com.google.common.collect.HashMultiset;
import com.google.common.collect.Iterables;
import com.google.common.collect.Multisets;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ads extends acd {
    protected ads() {
        this.a(true);
    }

    @Environment(EnvType.CLIENT)
    public static azr a(int var0, ahn var1) {
        String var2 = "map_" + var0;
        azr var3 = (azr)var1.a(azr.class, var2);
        if (var3 == null) {
            var3 = new azr(var2);
            var1.a(var2, var3);
        }

        return var3;
    }

    public azr a(ado var1, ahn var2) {
        String var3 = "map_" + var1.k();
        azr var4 = (azr)var2.a(azr.class, var3);
        if (var4 == null && !var2.C) {
            var1.b(var2.b("map"));
            var3 = "map_" + var1.k();
            var4 = new azr(var3);
            var4.d = 3;
            int var5 = 128 * (1 << var4.d);
            var4.a = Math.round((float)var2.O().c() / var5) * var5;
            var4.b = Math.round(var2.O().e() / var5) * var5;
            var4.c = (byte)var2.s.r();
            var4.c();
            var2.a(var3, var4);
        }

        return var4;
    }

    public void a(ahn var1, ru var2, azr var3) {
        if (var1.s.r() == var3.c && var2 instanceof zh) {
            int var4 = 1 << var3.d;
            int var5 = var3.a;
            int var6 = var3.b;
            int var7 = py.c(var2.s - var5) / var4 + 64;
            int var8 = py.c(var2.u - var6) / var4 + 64;
            int var9 = 128 / var4;
            if (var1.s.p()) {
                var9 /= 2;
            }

            azs var10 = var3.a((zh)var2);
            var10.d++;

            for (int var11 = var7 - var9 + 1; var11 < var7 + var9; var11++) {
                if ((var11 & 15) == (var10.d & 15)) {
                    int var12 = 255;
                    int var13 = 0;
                    double var14 = 0.0;

                    for (int var16 = var8 - var9 - 1; var16 < var8 + var9; var16++) {
                        if (var11 >= 0 && var16 >= -1 && var11 < 128 && var16 < 128) {
                            int var17 = var11 - var7;
                            int var18 = var16 - var8;
                            boolean var19 = var17 * var17 + var18 * var18 > (var9 - 2) * (var9 - 2);
                            int var20 = (var5 / var4 + var11 - 64) * var4;
                            int var21 = (var6 / var4 + var16 - 64) * var4;
                            HashMultiset var22 = HashMultiset.create();
                            aqz var23 = var1.f(new cw(var20, 0, var21));
                            if (!var23.f()) {
                                int var24 = var20 & 15;
                                int var25 = var21 & 15;
                                int var26 = 0;
                                double var27 = 0.0;
                                if (var1.s.p()) {
                                    int var29 = var20 + var21 * 231871;
                                    var29 = var29 * var29 * 31287121 + var29 * 11;
                                    if ((var29 >> 20 & 1) == 0) {
                                        var22.add(ajz.d.f(0), 10);
                                    } else {
                                        var22.add(ajz.b.f(0), 100);
                                    }

                                    var27 = 100.0;
                                } else {
                                    for (int var38 = 0; var38 < var4; var38++) {
                                        for (int var30 = 0; var30 < var4; var30++) {
                                            int var31 = var23.b(var38 + var24, var30 + var25) + 1;
                                            aju var32 = ajz.a;
                                            int var33 = 0;
                                            if (var31 > 1) {
                                                do {
                                                    var32 = var23.a(var38 + var24, --var31, var30 + var25);
                                                    var33 = var23.b(var38 + var24, var31, var30 + var25);
                                                } while (var32.f(var33) == aye.b && var31 > 0);

                                                if (var31 > 0 && var32.o().d()) {
                                                    int var34 = var31 - 1;

                                                    aju var35;
                                                    do {
                                                        var35 = var23.a(var38 + var24, var34--, var30 + var25);
                                                        var26++;
                                                    } while (var34 > 0 && var35.o().d());
                                                }
                                            }

                                            var27 += (double)var31 / (var4 * var4);
                                            var22.add(var32.f(var33));
                                        }
                                    }
                                }

                                var26 /= var4 * var4;
                                double var39 = (var27 - var14) * 4.0 / (var4 + 4) + ((var11 + var16 & 1) - 0.5) * 0.4;
                                byte var41 = 1;
                                if (var39 > 0.6) {
                                    var41 = 2;
                                }

                                if (var39 < -0.6) {
                                    var41 = 0;
                                }

                                aye var42 = Iterables.getFirst(Multisets.copyHighestCountFirst(var22), aye.b);
                                if (var42 == aye.n) {
                                    var39 = var26 * 0.1 + (var11 + var16 & 1) * 0.2;
                                    var41 = 1;
                                    if (var39 < 0.5) {
                                        var41 = 2;
                                    }

                                    if (var39 > 0.9) {
                                        var41 = 0;
                                    }
                                }

                                var14 = var27;
                                if (var16 >= 0 && var17 * var17 + var18 * var18 < var9 * var9 && (!var19 || (var11 + var16 & 1) != 0)) {
                                    byte var43 = var3.e[var11 + var16 * 128];
                                    byte var44 = (byte)(var42.M * 4 + var41);
                                    if (var43 != var44) {
                                        if (var12 > var16) {
                                            var12 = var16;
                                        }

                                        if (var13 < var16) {
                                            var13 = var16;
                                        }

                                        var3.e[var11 + var16 * 128] = var44;
                                    }
                                }
                            }
                        }
                    }

                    if (var12 <= var13) {
                        var3.a(var11, var12, var13);
                    }
                }
            }
        }
    }

    @Override
    public void a(ado var1, ahn var2, ru var3, int var4, boolean var5) {
        if (!var2.C) {
            azr var6 = this.a(var1, var2);
            if (var3 instanceof zh) {
                zh var7 = (zh)var3;
                var6.a(var7, var1);
            }

            if (var5) {
                this.a(var2, var3, var6);
            }
        }
    }

    @Override
    public gf c(ado var1, ahn var2, zh var3) {
        byte[] var4 = this.a(var1, var2).a(var1, var2, var3);
        return var4 == null ? null : new hs(var1.k(), var4);
    }

    @Override
    public void d(ado var1, ahn var2, zh var3) {
        if (var1.p() && var1.q().n("map_is_scaling")) {
            azr var4 = adp.aY.a(var1, var2);
            var1.b(var2.b("map"));
            azr var5 = new azr("map_" + var1.k());
            var5.d = (byte)(var4.d + 1);
            if (var5.d > 4) {
                var5.d = 4;
            }

            var5.a = var4.a;
            var5.b = var4.b;
            var5.c = var4.c;
            var5.c();
            var2.a("map_" + var1.k(), var5);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(ado var1, zh var2, List var3, boolean var4) {
        azr var5 = this.a(var1, var2.o);
        if (var4) {
            if (var5 == null) {
                var3.add("Unknown map");
            } else {
                var3.add("Scaling at 1:" + (1 << var5.d));
                var3.add("(Level " + var5.d + "/" + 4 + ")");
            }
        }
    }
}

