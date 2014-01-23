import java.util.Random;

public abstract class ate extends asf {
    protected final int a;
    protected final int b;
    protected final int c;
    protected int d;

    public ate(boolean var1, int var2, int var3, int var4, int var5) {
        super(var1);
        this.a = var2;
        this.d = var3;
        this.b = var4;
        this.c = var5;
    }

    protected int a(Random var1) {
        int var2 = var1.nextInt(3) + this.a;
        if (this.d > 1) {
            var2 += var1.nextInt(this.d);
        }

        return var2;
    }

    private boolean c(ahn var1, cw var2, int var3) {
        boolean var4 = true;
        if (var2.o() >= 1 && var2.o() + var3 + 1 <= 256) {
            for (int var5 = 0; var5 <= 1 + var3; var5++) {
                byte var6 = 2;
                if (var5 == 0) {
                    var6 = 1;
                } else if (var5 >= 1 + var3 - 2) {
                    var6 = 2;
                }

                for (int var7 = -var6; var7 <= var6 && var4; var7++) {
                    for (int var8 = -var6; var8 <= var6 && var4; var8++) {
                        if (var2.o() + var5 < 0 || var2.o() + var5 >= 256 || !this.a(var1.c(var2.a(var7, var5, var8)))) {
                            var4 = false;
                        }
                    }
                }
            }

            return var4;
        } else {
            return false;
        }
    }

    private boolean a(cw var1, ahn var2) {
        cw var3 = var1.b();
        aju var4 = var2.c(var3);
        if ((var4 == ajz.c || var4 == ajz.d) && var1.o() >= 2) {
            var2.d(var3, ajz.d, 0, 2);
            var2.d(var3.f(), ajz.d, 0, 2);
            var2.d(var3.d(), ajz.d, 0, 2);
            var2.d(var3.d().f(), ajz.d, 0, 2);
            return true;
        } else {
            return false;
        }
    }

    protected boolean a(ahn var1, Random var2, cw var3, int var4) {
        return this.c(var1, var3, var4) && this.a(var3, var1);
    }

    protected void a(ahn var1, cw var2, int var3) {
        int var4 = var3 * var3;

        for (int var5 = -var3; var5 <= var3 + 1; var5++) {
            for (int var6 = -var3; var6 <= var3 + 1; var6++) {
                int var7 = var5 - 1;
                int var8 = var6 - 1;
                if (var5 * var5 + var6 * var6 <= var4
                    || var7 * var7 + var8 * var8 <= var4
                    || var5 * var5 + var8 * var8 <= var4
                    || var7 * var7 + var6 * var6 <= var4) {
                    cw var9 = var2.a(var5, 0, var6);
                    ayc var10 = var1.c(var9).o();
                    if (var10 == ayc.a || var10 == ayc.j) {
                        this.a(var1, var9, ajz.t, this.c);
                    }
                }
            }
        }
    }

    protected void b(ahn var1, cw var2, int var3) {
        int var4 = var3 * var3;

        for (int var5 = -var3; var5 <= var3; var5++) {
            for (int var6 = -var3; var6 <= var3; var6++) {
                if (var5 * var5 + var6 * var6 <= var4) {
                    cw var7 = var2.a(var5, 0, var6);
                    ayc var8 = var1.c(var7).o();
                    if (var8 == ayc.a || var8 == ayc.j) {
                        this.a(var1, var7, ajz.t, this.c);
                    }
                }
            }
        }
    }
}

