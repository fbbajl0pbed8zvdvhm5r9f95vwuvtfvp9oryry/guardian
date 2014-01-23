import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aop extends aju {
    private static final int[][] a = new int[][]{{2, 6}, {3, 7}, {2, 3}, {6, 7}, {0, 4}, {1, 5}, {0, 1}, {4, 5}};
    private final aju b;
    private final int M;
    private boolean N;
    private int O;

    protected aop(aju var1, int var2) {
        super(var1.J);
        this.b = var1;
        this.M = var2;
        this.c(var1.v);
        this.b(var1.w / 3.0F);
        this.a(var1.H);
        this.g(255);
        this.a(ace.b);
    }

    @Override
    public void a(ahw var1, cw var2) {
        if (this.N) {
            this.a(
                0.5F * (this.O % 2),
                0.5F * (this.O / 2 % 2),
                0.5F * (this.O / 4 % 2),
                0.5F + 0.5F * (this.O % 2),
                0.5F + 0.5F * (this.O / 2 % 2),
                0.5F + 0.5F * (this.O / 4 % 2)
            );
        } else {
            this.a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    @Override
    public boolean c() {
        return false;
    }

    @Override
    public boolean d() {
        return false;
    }

    @Override
    public int b() {
        return 10;
    }

    public void e(ahw var1, cw var2) {
        int var3 = var1.g(var2);
        if ((var3 & 4) != 0) {
            this.a(0.0F, 0.5F, 0.0F, 1.0F, 1.0F, 1.0F);
        } else {
            this.a(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
        }
    }

    public static boolean a(aju var0) {
        return var0 instanceof aop;
    }

    private boolean a(ahw var1, cw var2, int var3) {
        aju var4 = var1.c(var2);
        return a(var4) && var1.g(var2) == var3;
    }

    public boolean f(ahw var1, cw var2) {
        int var3 = var1.g(var2);
        int var4 = var3 & 3;
        float var5 = 0.5F;
        float var6 = 1.0F;
        if ((var3 & 4) != 0) {
            var5 = 0.0F;
            var6 = 0.5F;
        }

        float var7 = 0.0F;
        float var8 = 1.0F;
        float var9 = 0.0F;
        float var10 = 0.5F;
        boolean var11 = true;
        if (var4 == 0) {
            var7 = 0.5F;
            var10 = 1.0F;
            aju var12 = var1.c(var2.f());
            int var13 = var1.g(var2.f());
            if (a(var12) && (var3 & 4) == (var13 & 4)) {
                int var14 = var13 & 3;
                if (var14 == 3 && !this.a(var1, var2.d(), var3)) {
                    var10 = 0.5F;
                    var11 = false;
                } else if (var14 == 2 && !this.a(var1, var2.c(), var3)) {
                    var9 = 0.5F;
                    var11 = false;
                }
            }
        } else if (var4 == 1) {
            var8 = 0.5F;
            var10 = 1.0F;
            aju var15 = var1.c(var2.e());
            int var18 = var1.g(var2.e());
            if (a(var15) && (var3 & 4) == (var18 & 4)) {
                int var21 = var18 & 3;
                if (var21 == 3 && !this.a(var1, var2.d(), var3)) {
                    var10 = 0.5F;
                    var11 = false;
                } else if (var21 == 2 && !this.a(var1, var2.c(), var3)) {
                    var9 = 0.5F;
                    var11 = false;
                }
            }
        } else if (var4 == 2) {
            var9 = 0.5F;
            var10 = 1.0F;
            aju var16 = var1.c(var2.d());
            int var19 = var1.g(var2.d());
            if (a(var16) && (var3 & 4) == (var19 & 4)) {
                int var22 = var19 & 3;
                if (var22 == 1 && !this.a(var1, var2.f(), var3)) {
                    var8 = 0.5F;
                    var11 = false;
                } else if (var22 == 0 && !this.a(var1, var2.e(), var3)) {
                    var7 = 0.5F;
                    var11 = false;
                }
            }
        } else if (var4 == 3) {
            aju var17 = var1.c(var2.c());
            int var20 = var1.g(var2.c());
            if (a(var17) && (var3 & 4) == (var20 & 4)) {
                int var23 = var20 & 3;
                if (var23 == 1 && !this.a(var1, var2.f(), var3)) {
                    var8 = 0.5F;
                    var11 = false;
                } else if (var23 == 0 && !this.a(var1, var2.e(), var3)) {
                    var7 = 0.5F;
                    var11 = false;
                }
            }
        }

        this.a(var7, var5, var9, var8, var6, var10);
        return var11;
    }

    public boolean g(ahw var1, cw var2) {
        int var3 = var1.g(var2);
        int var4 = var3 & 3;
        float var5 = 0.5F;
        float var6 = 1.0F;
        if ((var3 & 4) != 0) {
            var5 = 0.0F;
            var6 = 0.5F;
        }

        float var7 = 0.0F;
        float var8 = 0.5F;
        float var9 = 0.5F;
        float var10 = 1.0F;
        boolean var11 = false;
        if (var4 == 0) {
            aju var12 = var1.c(var2.e());
            int var13 = var1.g(var2.e());
            if (a(var12) && (var3 & 4) == (var13 & 4)) {
                int var14 = var13 & 3;
                if (var14 == 3 && !this.a(var1, var2.c(), var3)) {
                    var9 = 0.0F;
                    var10 = 0.5F;
                    var11 = true;
                } else if (var14 == 2 && !this.a(var1, var2.d(), var3)) {
                    var9 = 0.5F;
                    var10 = 1.0F;
                    var11 = true;
                }
            }
        } else if (var4 == 1) {
            aju var15 = var1.c(var2.f());
            int var18 = var1.g(var2.f());
            if (a(var15) && (var3 & 4) == (var18 & 4)) {
                var7 = 0.5F;
                var8 = 1.0F;
                int var21 = var18 & 3;
                if (var21 == 3 && !this.a(var1, var2.c(), var3)) {
                    var9 = 0.0F;
                    var10 = 0.5F;
                    var11 = true;
                } else if (var21 == 2 && !this.a(var1, var2.d(), var3)) {
                    var9 = 0.5F;
                    var10 = 1.0F;
                    var11 = true;
                }
            }
        } else if (var4 == 2) {
            aju var16 = var1.c(var2.c());
            int var19 = var1.g(var2.c());
            if (a(var16) && (var3 & 4) == (var19 & 4)) {
                var9 = 0.0F;
                var10 = 0.5F;
                int var22 = var19 & 3;
                if (var22 == 1 && !this.a(var1, var2.e(), var3)) {
                    var11 = true;
                } else if (var22 == 0 && !this.a(var1, var2.f(), var3)) {
                    var7 = 0.5F;
                    var8 = 1.0F;
                    var11 = true;
                }
            }
        } else if (var4 == 3) {
            aju var17 = var1.c(var2.d());
            int var20 = var1.g(var2.d());
            if (a(var17) && (var3 & 4) == (var20 & 4)) {
                int var23 = var20 & 3;
                if (var23 == 1 && !this.a(var1, var2.e(), var3)) {
                    var11 = true;
                } else if (var23 == 0 && !this.a(var1, var2.f(), var3)) {
                    var7 = 0.5F;
                    var8 = 1.0F;
                    var11 = true;
                }
            }
        }

        if (var11) {
            this.a(var7, var5, var9, var8, var6, var10);
        }

        return var11;
    }

    @Override
    public void a(ahn var1, cw var2, bbd var3, List var4, ru var5) {
        this.e(var1, var2);
        super.a(var1, var2, var3, var4, var5);
        boolean var6 = this.f((ahw)var1, var2);
        super.a(var1, var2, var3, var4, var5);
        if (var6 && this.g(var1, var2)) {
            super.a(var1, var2, var3, var4, var5);
        }

        this.a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(ahn var1, cw var2, Random var3) {
        this.b.a(var1, var2, var3);
    }

    @Override
    public void a(ahn var1, cw var2, zh var3) {
        this.b.a(var1, var2, var3);
    }

    @Override
    public void b(ahn var1, cw var2, int var3) {
        this.b.b(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int c(ahw var1, cw var2) {
        return this.b.c(var1, var2);
    }

    @Override
    public float a(ru var1) {
        return this.b.a(var1);
    }

    @Override
    public int a(ahn var1) {
        return this.b.a(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return this.b.i();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        return this.b.a(var1, this.M);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public bbd f(ahn var1, cw var2) {
        return this.b.f(var1, var2);
    }

    @Override
    public bbg a(ahn var1, cw var2, ru var3, bbg var4) {
        return this.b.a(var1, var2, var3, var4);
    }

    @Override
    public boolean w() {
        return this.b.w();
    }

    @Override
    public boolean a(int var1, boolean var2) {
        return this.b.a(var1, var2);
    }

    @Override
    public boolean b(ahn var1, cw var2) {
        return this.b.b(var1, var2);
    }

    @Override
    public void b_(ahn var1, cw var2) {
        this.a(var1, var2, ajz.a);
        this.b.b_(var1, var2);
    }

    @Override
    public void a(ahn var1, cw var2, aju var3, int var4) {
        this.b.a(var1, var2, var3, var4);
    }

    @Override
    public void b(ahn var1, cw var2, ru var3) {
        this.b.b(var1, var2, var3);
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        this.b.b(var1, var2, var3);
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        return this.b.a(var1, var2, var3, de.a, 0.0F, 0.0F, 0.0F);
    }

    @Override
    public void a(ahn var1, cw var2, ahi var3) {
        this.b.a(var1, var2, var3);
    }

    @Override
    public aye f(int var1) {
        return this.b.f(this.M);
    }

    @Override
    public void a(ahn var1, cw var2, sr var3, ado var4) {
        int var5 = py.c(var3.y * 4.0F / 360.0F + 0.5) & 3;
        int var6 = var1.g(var2) & 4;
        if (var5 == 0) {
            var1.a(var2, 2 | var6, 2);
        }

        if (var5 == 1) {
            var1.a(var2, 1 | var6, 2);
        }

        if (var5 == 2) {
            var1.a(var2, 3 | var6, 2);
        }

        if (var5 == 3) {
            var1.a(var2, 0 | var6, 2);
        }
    }

    @Override
    public int a(ahn var1, cw var2, de var3, float var4, float var5, float var6, int var7) {
        return var3 != de.a && (var3 == de.b || !(var5 > 0.5)) ? var7 : var7 | 4;
    }

    @Override
    public bbe a(ahn var1, cw var2, bbg var3, bbg var4) {
        bbe[] var5 = new bbe[8];
        int var6 = var1.g(var2);
        int var7 = var6 & 3;
        boolean var8 = (var6 & 4) == 4;
        int[] var9 = a[var7 + (var8 ? 4 : 0)];
        this.N = true;

        for (int var10 = 0; var10 < 8; var10++) {
            this.O = var10;

            for (int var14 : var9) {
                if (var14 == var10) {
                }
            }

            var5[var10] = super.a(var1, var2, var3, var4);
        }

        for (int var24 : var9) {
            var5[var24] = null;
        }

        bbe var20 = null;
        double var22 = 0.0;

        for (bbe var16 : var5) {
            if (var16 != null) {
                double var17 = var16.c.g(var4);
                if (var17 > var22) {
                    var20 = var16;
                    var22 = var17;
                }
            }
        }

        return var20;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
    }
}

