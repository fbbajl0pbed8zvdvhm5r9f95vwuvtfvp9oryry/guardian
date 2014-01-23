import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;

public class ar extends v {
    @Override
    public String c() {
        return "clone";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.clone.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length < 9) {
            throw new cu("commands.clone.usage");
        }

        cw var3 = a(var1, var2, 0, false);
        cw var4 = a(var1, var2, 3, false);
        cw var5 = a(var1, var2, 6, false);
        atz var6 = new atz(var3, var4);
        atz var7 = new atz(var5, var5.a(var6.b()));
        int var8 = var6.c() * var6.d() * var6.e();
        if (var8 > 4096) {
            throw new co("commands.clone.tooManyBlocks", var8, 4096);
        }

        if (var6.a(var7)) {
            throw new co("commands.clone.noOverlap");
        }

        if (var6.b >= 0 && var6.e < 256 && var7.b >= 0 && var7.e < 256) {
            ahn var9 = var1.d();
            if (var9.a(var6) && var9.a(var7)) {
                boolean var10 = false;
                if (var2.length >= 10 && var2[9].equals("masked")) {
                    var10 = true;
                }

                ArrayList var11 = Lists.newArrayList();
                ArrayList var12 = Lists.newArrayList();
                ArrayList var13 = Lists.newArrayList();
                cw var14 = new cw(var7.a - var6.a, var7.b - var6.b, var7.c - var6.c);

                for (int var15 = var6.c; var15 <= var6.f; var15++) {
                    for (int var16 = var6.b; var16 <= var6.e; var16++) {
                        for (int var17 = var6.a; var17 <= var6.d; var17++) {
                            cw var18 = new cw(var17, var16, var15);
                            cw var19 = var18.a(var14);
                            aju var20 = var9.c(var18);
                            if ((!var10 || var20 != ajz.a) && var20 != null) {
                                app var21 = var9.r(var19);
                                if (var21 != null) {
                                    var9.s(var19);
                                    var9.d(var19, ajz.a, 0, 4);
                                }

                                int var22 = var9.g(var18);
                                app var23 = var9.r(var18);
                                if (var23 != null) {
                                    var12.add(new as(var18, var19, var20, var22));
                                } else if (!var20.j() && !var20.d()) {
                                    var13.add(new as(var18, var19, var20, var22));
                                } else {
                                    var11.add(new as(var18, var19, var20, var22));
                                }
                            }
                        }
                    }
                }

                var8 = 0;

                for (as var30 : var11) {
                    if (a(var9, var30)) {
                        var8++;
                    }
                }

                for (as var31 : var12) {
                    if (a(var9, var31)) {
                        var8++;
                    }

                    app var36 = var9.r(var31.a);
                    app var39 = var9.r(var31.b);
                    if (var36 != null && var39 != null) {
                        ea var41 = new ea();
                        var36.b(var41);
                        var41.a("x", var31.b.n());
                        var41.a("y", var31.b.o());
                        var41.a("z", var31.b.p());
                        var39.a(var41);
                    }
                }

                for (as var32 : var13) {
                    if (a(var9, var32)) {
                        var8++;
                    }
                }

                for (as var33 : var12) {
                    var9.a(var33.b, var33.d, 4);
                }

                ArrayList var29 = Lists.newArrayList();
                var29.addAll(var11);
                var29.addAll(var13);
                var29.addAll(var12);

                for (as var37 : var29) {
                    var9.c(var37.b, var37.c);
                }

                List var35 = var9.a(var6, false);
                if (var35 != null) {
                    for (aid var40 : var35) {
                        if (var6.b(var40.a)) {
                            cw var42 = var40.a.a(var14);
                            var9.b(var42, var40.a(), (int)(var40.b - var9.O().f()), var40.c);
                        }
                    }
                }

                a(var1, "commands.clone.success", var8);
            } else {
                throw new co("commands.clone.outOfWorld");
            }
        } else {
            throw new co("commands.clone.outOfWorld");
        }
    }

    @Override
    public List a(aa var1, String[] var2) {
        return var2.length == 10 ? a(var2, "replace", "masked") : null;
    }

    private static boolean a(ahn var0, as var1) {
        return var0.d(var1.b, var1.c, var1.d, 2);
    }
}

