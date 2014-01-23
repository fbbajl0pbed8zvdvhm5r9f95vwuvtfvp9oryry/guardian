import java.util.List;

public class ba extends v {
    @Override
    public String c() {
        return "fill";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.fill.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length < 7) {
            throw new cu("commands.fill.usage");
        }

        cw var3 = a(var1, var2, 0, false);
        cw var4 = a(var1, var2, 3, false);
        aju var5 = v.e(var1, var2[6]);
        int var6 = 0;
        if (var2.length >= 8) {
            var6 = a(var2[7], 0, 15);
        }

        cw var7 = new cw(Math.min(var3.n(), var4.n()), Math.min(var3.o(), var4.o()), Math.min(var3.p(), var4.p()));
        cw var8 = new cw(Math.max(var3.n(), var4.n()), Math.max(var3.o(), var4.o()), Math.max(var3.p(), var4.p()));
        int var9 = (var8.n() - var7.n() + 1) * (var8.o() - var7.o() + 1) * (var8.p() - var7.p() + 1);
        if (var9 > 4096) {
            throw new co("commands.fill.tooManyBlocks", var9, 4096);
        }

        if (var7.o() >= 0 && var8.o() < 256) {
            ahn var10 = var1.d();

            for (int var11 = var7.p(); var11 < var8.p() + 16; var11 += 16) {
                for (int var12 = var7.n(); var12 < var8.n() + 16; var12 += 16) {
                    if (!var10.e(new cw(var12, var8.o() - var7.o(), var11))) {
                        throw new co("commands.fill.outOfWorld");
                    }
                }
            }

            ea var21 = new ea();
            boolean var22 = false;
            if (var2.length >= 10 && var5.v()) {
                String var13 = a(var1, var2, 9).c();

                try {
                    ep var14 = es.a(var13);
                    if (!(var14 instanceof ea)) {
                        throw new co("commands.fill.tagError", "Not a valid tag");
                    }

                    var21 = (ea)var14;
                    var22 = true;
                } catch (er var19) {
                    throw new co("commands.fill.tagError", var19.getMessage());
                }
            }

            var9 = 0;

            for (int var23 = var7.p(); var23 <= var8.p(); var23++) {
                for (int var25 = var7.o(); var25 <= var8.o(); var25++) {
                    for (int var15 = var7.n(); var15 <= var8.n(); var15++) {
                        cw var16 = new cw(var15, var25, var23);
                        if (var2.length >= 9) {
                            if (!var2[8].equals("outline") && !var2[8].equals("hollow")) {
                                if (var2[8].equals("destroy")) {
                                    var10.a(var16, true);
                                } else if (var2[8].equals("keep")) {
                                    if (!var10.d(var16)) {
                                        continue;
                                    }
                                } else if (var2[8].equals("replace") && !var5.v()) {
                                    if (var2.length > 9) {
                                        aju var17 = v.e(var1, var2[9]);
                                        if (var10.c(var16) != var17) {
                                            continue;
                                        }
                                    }

                                    if (var2.length > 10) {
                                        int var29 = v.a(var2[10]);
                                        if (var10.g(var16) != var29) {
                                            continue;
                                        }
                                    }
                                }
                            } else if (var15 != var7.n()
                                && var15 != var8.n()
                                && var25 != var7.o()
                                && var25 != var8.o()
                                && var23 != var7.p()
                                && var23 != var8.p()) {
                                if (var2[8].equals("hollow")) {
                                    var10.d(var16, ajz.a, 0, 2);
                                }
                                continue;
                            }
                        }

                        app var30 = var10.r(var16);
                        if (var30 != null) {
                            var10.s(var16);
                            var10.d(var16, ajz.a, 0, 4);
                        }

                        if (var10.d(var16, var5, var6, 2)) {
                            var9++;
                            if (var22) {
                                app var18 = var10.r(var16);
                                if (var18 != null) {
                                    var21.a("x", var16.n());
                                    var21.a("y", var16.o());
                                    var21.a("z", var16.p());
                                    var18.a(var21);
                                }
                            }
                        }
                    }
                }
            }

            for (int var24 = var7.p(); var24 <= var8.p(); var24++) {
                for (int var26 = var7.o(); var26 <= var8.o(); var26++) {
                    for (int var27 = var7.n(); var27 <= var8.n(); var27++) {
                        if (var27 == var7.n() || var27 == var8.n() || var26 == var7.o() || var26 == var8.o() || var24 == var7.p() || var24 == var8.p()) {
                            cw var28 = new cw(var27, var26, var24);
                            aju var31 = var10.c(var28);
                            var10.c(var28, var31);
                        }
                    }
                }
            }

            a(var1, "commands.fill.success", var9);
        } else {
            throw new co("commands.fill.outOfWorld");
        }
    }

    @Override
    public List a(aa var1, String[] var2) {
        if (var2.length == 7) {
            return a(var2, aju.c.b());
        } else {
            return var2.length == 9 ? a(var2, "replace", "destroy", "keep", "hollow", "outline") : null;
        }
    }
}

