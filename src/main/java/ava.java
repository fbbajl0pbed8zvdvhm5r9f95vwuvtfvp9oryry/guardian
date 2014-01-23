import java.util.List;
import java.util.Random;

abstract class ava extends awr {
    protected static final qo[] a = new qo[]{
        new qo(adp.i, 0, 1, 3, 5),
        new qo(adp.j, 0, 1, 5, 5),
        new qo(adp.k, 0, 1, 3, 15),
        new qo(adp.B, 0, 1, 1, 5),
        new qo(adp.ah, 0, 1, 1, 5),
        new qo(adp.d, 0, 1, 1, 5),
        new qo(adp.bm, 0, 3, 7, 5),
        new qo(adp.av, 0, 1, 1, 10),
        new qo(adp.bY, 0, 1, 1, 8),
        new qo(adp.bX, 0, 1, 1, 5),
        new qo(adp.bZ, 0, 1, 1, 3)
    };

    public ava() {
    }

    protected ava(int var1) {
        super(var1);
    }

    @Override
    protected void b(ea var1) {
    }

    @Override
    protected void a(ea var1) {
    }

    private int a(List var1) {
        boolean var2 = false;
        int var3 = 0;

        for (avb var5 : var1) {
            if (var5.d > 0 && var5.c < var5.d) {
                var2 = true;
            }

            var3 += var5.b;
        }

        return var2 ? var3 : -1;
    }

    private ava a(ave var1, List var2, List var3, Random var4, int var5, int var6, int var7, de var8, int var9) {
        int var10 = this.a(var2);
        boolean var11 = var10 > 0 && var9 <= 30;
        int var12 = 0;

        while (var12 < 5 && var11) {
            var12++;
            int var13 = var4.nextInt(var10);

            for (avb var15 : var2) {
                var13 -= var15.b;
                if (var13 < 0) {
                    if (!var15.a(var9) || var15 == var1.b && !var15.e) {
                        break;
                    }

                    ava var16 = aul.a(var15, var3, var4, var5, var6, var7, var8, var9);
                    if (var16 != null) {
                        var15.c++;
                        var1.b = var15;
                        if (!var15.a()) {
                            var2.remove(var15);
                        }

                        return var16;
                    }
                }
            }
        }

        return auo.a(var3, var4, var5, var6, var7, var8, var9);
    }

    private awr a(ave var1, List var2, Random var3, int var4, int var5, int var6, de var7, int var8, boolean var9) {
        if (Math.abs(var4 - var1.c().a) <= 112 && Math.abs(var6 - var1.c().c) <= 112) {
            List var10 = var1.c;
            if (var9) {
                var10 = var1.d;
            }

            ava var11 = this.a(var1, var10, var2, var3, var4, var5, var6, var7, var8 + 1);
            if (var11 != null) {
                var2.add(var11);
                var1.e.add(var11);
            }

            return var11;
        } else {
            return auo.a(var2, var3, var4, var5, var6, var7, var8);
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected awr a(ave var1, List var2, Random var3, int var4, int var5, boolean var6) {
        if (this.g != null) {
            switch (this.g) {
                case c:
                    return this.a(var1, var2, var3, this.f.a + var4, this.f.b + var5, this.f.c - 1, this.g, this.d(), var6);
                case d:
                    return this.a(var1, var2, var3, this.f.a + var4, this.f.b + var5, this.f.f + 1, this.g, this.d(), var6);
                case e:
                    return this.a(var1, var2, var3, this.f.a - 1, this.f.b + var5, this.f.c + var4, this.g, this.d(), var6);
                case f:
                    return this.a(var1, var2, var3, this.f.d + 1, this.f.b + var5, this.f.c + var4, this.g, this.d(), var6);
            }
        }

        return null;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected awr b(ave var1, List var2, Random var3, int var4, int var5, boolean var6) {
        if (this.g != null) {
            switch (this.g) {
                case c:
                    return this.a(var1, var2, var3, this.f.a - 1, this.f.b + var4, this.f.c + var5, de.e, this.d(), var6);
                case d:
                    return this.a(var1, var2, var3, this.f.a - 1, this.f.b + var4, this.f.c + var5, de.e, this.d(), var6);
                case e:
                    return this.a(var1, var2, var3, this.f.a + var5, this.f.b + var4, this.f.c - 1, de.c, this.d(), var6);
                case f:
                    return this.a(var1, var2, var3, this.f.a + var5, this.f.b + var4, this.f.c - 1, de.c, this.d(), var6);
            }
        }

        return null;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected awr c(ave var1, List var2, Random var3, int var4, int var5, boolean var6) {
        if (this.g != null) {
            switch (this.g) {
                case c:
                    return this.a(var1, var2, var3, this.f.d + 1, this.f.b + var4, this.f.c + var5, de.f, this.d(), var6);
                case d:
                    return this.a(var1, var2, var3, this.f.d + 1, this.f.b + var4, this.f.c + var5, de.f, this.d(), var6);
                case e:
                    return this.a(var1, var2, var3, this.f.a + var5, this.f.b + var4, this.f.f + 1, de.d, this.d(), var6);
                case f:
                    return this.a(var1, var2, var3, this.f.a + var5, this.f.b + var4, this.f.f + 1, de.d, this.d(), var6);
            }
        }

        return null;
    }

    protected static boolean a(atz var0) {
        return var0 != null && var0.b > 10;
    }
}

