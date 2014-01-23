import java.util.Random;

public class ali extends amo {
    int a;
    boolean[] b = new boolean[4];
    int[] M = new int[4];

    protected ali(ayc var1) {
        super(var1);
    }

    private void n(ahn var1, cw var2) {
        int var3 = var1.g(var2);
        var1.d(var2, aju.e(aju.b(this) + 1), var3, 2);
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        int var4 = this.l(var1, var2);
        byte var5 = 1;
        if (this.J == ayc.i && !var1.s.o()) {
            var5 = 2;
        }

        boolean var6 = true;
        int var7 = this.a(var1);
        if (var4 > 0) {
            int var8 = -100;
            this.a = 0;
            var8 = this.a(var1, var2.e(), var8);
            var8 = this.a(var1, var2.f(), var8);
            var8 = this.a(var1, var2.c(), var8);
            var8 = this.a(var1, var2.d(), var8);
            int var9 = var8 + var5;
            if (var9 >= 8 || var8 < 0) {
                var9 = -1;
            }

            if (this.l(var1, var2.a()) >= 0) {
                int var10 = this.l(var1, var2.a());
                if (var10 >= 8) {
                    var9 = var10;
                } else {
                    var9 = var10 + 8;
                }
            }

            if (this.a >= 2 && this.J == ayc.h) {
                if (var1.c(var2.b()).o().a()) {
                    var9 = 0;
                } else if (var1.c(var2.b()).o() == this.J && var1.g(var2.b()) == 0) {
                    var9 = 0;
                }
            }

            if (this.J == ayc.i && var4 < 8 && var9 < 8 && var9 > var4 && var3.nextInt(4) != 0) {
                var7 *= 4;
            }

            if (var9 == var4) {
                if (var6) {
                    this.n(var1, var2);
                }
            } else {
                var4 = var9;
                if (var4 < 0) {
                    var1.h(var2);
                } else {
                    var1.a(var2, var4, 2);
                    var1.a(var2, this, var7);
                    var1.d(var2, this);
                }
            }
        } else {
            this.n(var1, var2);
        }

        if (this.q(var1, var2.b())) {
            if (this.J == ayc.i && var1.c(var2.b()).o() == ayc.h) {
                var1.b(var2.b(), ajz.b);
                this.m(var1, var2.b());
                return;
            }

            if (var4 >= 8) {
                this.g(var1, var2.b(), var4);
            } else {
                this.g(var1, var2.b(), var4 + 8);
            }
        } else if (var4 >= 0 && (var4 == 0 || this.p(var1, var2.b()))) {
            boolean[] var15 = this.o(var1, var2);
            int var16 = var4 + var5;
            if (var4 >= 8) {
                var16 = 1;
            }

            if (var16 >= 8) {
                return;
            }

            if (var15[0]) {
                this.g(var1, var2.e(), var16);
            }

            if (var15[1]) {
                this.g(var1, var2.f(), var16);
            }

            if (var15[2]) {
                this.g(var1, var2.c(), var16);
            }

            if (var15[3]) {
                this.g(var1, var2.d(), var16);
            }
        }
    }

    private void g(ahn var1, cw var2, int var3) {
        if (this.q(var1, var2)) {
            aju var4 = var1.c(var2);
            if (var4 != ajz.a) {
                if (this.J == ayc.i) {
                    this.m(var1, var2);
                } else {
                    var4.b(var1, var2, var1.g(var2), 0);
                }
            }

            var1.d(var2, this, var3, 3);
        }
    }

    private int c(ahn var1, cw var2, int var3, int var4) {
        int var5 = 1000;

        for (int var6 = 0; var6 < 4; var6++) {
            if ((var6 != 0 || var4 != 1) && (var6 != 1 || var4 != 0) && (var6 != 2 || var4 != 3) && (var6 != 3 || var4 != 2)) {
                cw var7 = var2;
                if (var6 == 0) {
                    var7 = var7.e();
                }

                if (var6 == 1) {
                    var7 = var7.f();
                }

                if (var6 == 2) {
                    var7 = var7.c();
                }

                if (var6 == 3) {
                    var7 = var7.d();
                }

                if (!this.p(var1, var7) && (var1.c(var7).o() != this.J || var1.g(var7) != 0)) {
                    if (!this.p(var1, var7.b())) {
                        return var3;
                    }

                    if (var3 < 4) {
                        int var8 = this.c(var1, var7, var3 + 1, var6);
                        if (var8 < var5) {
                            var5 = var8;
                        }
                    }
                }
            }
        }

        return var5;
    }

    private boolean[] o(ahn var1, cw var2) {
        for (int var3 = 0; var3 < 4; var3++) {
            this.M[var3] = 1000;
            cw var4 = var2;
            if (var3 == 0) {
                var4 = var4.e();
            }

            if (var3 == 1) {
                var4 = var4.f();
            }

            if (var3 == 2) {
                var4 = var4.c();
            }

            if (var3 == 3) {
                var4 = var4.d();
            }

            if (!this.p(var1, var4) && (var1.c(var4).o() != this.J || var1.g(var4) != 0)) {
                if (this.p(var1, var4.b())) {
                    this.M[var3] = this.c(var1, var4, 1, var3);
                } else {
                    this.M[var3] = 0;
                }
            }
        }

        int var5 = this.M[0];

        for (int var6 = 1; var6 < 4; var6++) {
            if (this.M[var6] < var5) {
                var5 = this.M[var6];
            }
        }

        for (int var7 = 0; var7 < 4; var7++) {
            this.b[var7] = this.M[var7] == var5;
        }

        return this.b;
    }

    private boolean p(ahn var1, cw var2) {
        aju var3 = var1.c(var2);
        if (var3 == ajz.ao || var3 == ajz.av || var3 == ajz.an || var3 == ajz.ap || var3 == ajz.aH) {
            return true;
        } else {
            return var3.J == ayc.E ? true : var3.J.c();
        }
    }

    protected int a(ahn var1, cw var2, int var3) {
        int var4 = this.l(var1, var2);
        if (var4 < 0) {
            return var3;
        }

        if (var4 == 0) {
            this.a++;
        }

        if (var4 >= 8) {
            var4 = 0;
        }

        return var3 >= 0 && var4 >= var3 ? var3 : var4;
    }

    private boolean q(ahn var1, cw var2) {
        ayc var3 = var1.c(var2).o();
        if (var3 == this.J) {
            return false;
        } else {
            return var3 == ayc.i ? false : !this.p(var1, var2);
        }
    }

    @Override
    public void b_(ahn var1, cw var2) {
        super.b_(var1, var2);
        if (var1.c(var2) == this) {
            var1.a(var2, this, this.a(var1));
        }
    }

    @Override
    public boolean L() {
        return true;
    }
}

