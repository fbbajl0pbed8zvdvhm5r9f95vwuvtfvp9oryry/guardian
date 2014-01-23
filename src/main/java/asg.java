import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;

public class asg extends asf {
    private Random k;
    private ahn l;
    private cw m = cw.a;
    int a;
    int b;
    double c = 0.618;
    double d = 0.381;
    double e = 1.0;
    double f = 1.0;
    int g = 1;
    int h = 12;
    int i = 4;
    List j;

    public asg(boolean var1) {
        super(var1);
    }

    void a() {
        this.b = (int)(this.a * this.c);
        if (this.b >= this.a) {
            this.b = this.a - 1;
        }

        int var1 = (int)(1.382 + Math.pow(this.f * this.a / 13.0, 2.0));
        if (var1 < 1) {
            var1 = 1;
        }

        int var2 = this.m.o() + this.b;
        int var3 = this.a - this.i;
        this.j = Lists.newArrayList();
        this.j.add(new ash(this.m.b(var3), var2));

        for (; var3 >= 0; var3--) {
            float var4 = this.a(var3);
            if (!(var4 < 0.0F)) {
                for (int var5 = 0; var5 < var1; var5++) {
                    double var6 = this.e * var4 * (this.k.nextFloat() + 0.328);
                    double var8 = this.k.nextFloat() * 2.0F * Math.PI;
                    double var10 = var6 * Math.sin(var8) + 0.5;
                    double var12 = var6 * Math.cos(var8) + 0.5;
                    cw var14 = this.m.a(var10, var3 - 1, var12);
                    cw var15 = var14.b(this.i);
                    if (this.a(var14, var15) == -1) {
                        int var16 = this.m.n() - var14.n();
                        int var17 = this.m.p() - var14.p();
                        double var18 = var14.o() - Math.sqrt(var16 * var16 + var17 * var17) * this.d;
                        int var20 = var18 > var2 ? var2 : (int)var18;
                        cw var21 = new cw(this.m.n(), var20, this.m.p());
                        if (this.a(var21, var14) == -1) {
                            this.j.add(new ash(var14, var21.o()));
                        }
                    }
                }
            }
        }
    }

    void a(cw var1, float var2, aju var3) {
        int var4 = (int)(var2 + 0.618);

        for (int var5 = -var4; var5 <= var4; var5++) {
            for (int var6 = -var4; var6 <= var4; var6++) {
                if (Math.pow(Math.abs(var5) + 0.5, 2.0) + Math.pow(Math.abs(var6) + 0.5, 2.0) <= var2 * var2) {
                    cw var7 = var1.a(var5, 0, var6);
                    ayc var8 = this.l.c(var7).o();
                    if (var8 == ayc.a || var8 == ayc.j) {
                        this.a(this.l, var7, var3, 0);
                    }
                }
            }
        }
    }

    float a(int var1) {
        if (var1 < this.a * 0.3F) {
            return -1.0F;
        }

        float var2 = this.a / 2.0F;
        float var3 = var2 - var1;
        float var4 = py.c(var2 * var2 - var3 * var3);
        if (var3 == 0.0F) {
            var4 = var2;
        } else if (Math.abs(var3) >= var2) {
            return 0.0F;
        }

        return var4 * 0.5F;
    }

    float b(int var1) {
        if (var1 < 0 || var1 >= this.i) {
            return -1.0F;
        } else {
            return var1 != 0 && var1 != this.i - 1 ? 3.0F : 2.0F;
        }
    }

    void a(cw var1) {
        for (int var2 = 0; var2 < this.i; var2++) {
            this.a(var1.b(var2), this.b(var2), ajz.t);
        }
    }

    void a(cw var1, cw var2, aju var3) {
        cw var4 = var2.a(-var1.n(), -var1.o(), -var1.p());
        int var5 = this.b(var4);
        float var6 = (float)var4.n() / var5;
        float var7 = (float)var4.o() / var5;
        float var8 = (float)var4.p() / var5;

        for (int var9 = 0; var9 <= var5; var9++) {
            cw var10 = var1.a(0.5F + var9 * var6, 0.5F + var9 * var7, 0.5F + var9 * var8);
            int var11 = this.b(var1, var10);
            this.a(this.l, var10, var3, var11);
        }
    }

    private int b(cw var1) {
        int var2 = py.a(var1.n());
        int var3 = py.a(var1.o());
        int var4 = py.a(var1.p());
        if (var4 > var2 && var4 > var3) {
            return var4;
        } else {
            return var3 > var2 ? var3 : var2;
        }
    }

    private int b(cw var1, cw var2) {
        byte var3 = 0;
        int var4 = Math.abs(var2.n() - var1.n());
        int var5 = Math.abs(var2.p() - var1.p());
        int var6 = Math.max(var4, var5);
        if (var6 > 0) {
            if (var4 == var6) {
                var3 = 4;
            } else if (var5 == var6) {
                var3 = 8;
            }
        }

        return var3;
    }

    void b() {
        for (ash var2 : this.j) {
            this.a(var2);
        }
    }

    boolean c(int var1) {
        return var1 >= this.a * 0.2;
    }

    void c() {
        cw var1 = this.m;
        cw var2 = this.m.b(this.b);
        aju var3 = ajz.r;
        this.a(var1, var2, var3);
        if (this.g == 2) {
            this.a(var1.f(), var2.f(), var3);
            this.a(var1.f().d(), var2.f().d(), var3);
            this.a(var1.d(), var2.d(), var3);
        }
    }

    void d() {
        for (ash var2 : this.j) {
            int var3 = var2.q();
            cw var4 = new cw(this.m.n(), var3, this.m.p());
            if (this.c(var3 - this.m.o())) {
                this.a(var4, var2, ajz.r);
            }
        }
    }

    int a(cw var1, cw var2) {
        cw var3 = var2.a(-var1.n(), -var1.o(), -var1.p());
        int var4 = this.b(var3);
        float var5 = (float)var3.n() / var4;
        float var6 = (float)var3.o() / var4;
        float var7 = (float)var3.p() / var4;
        if (var4 == 0) {
            return -1;
        }

        for (int var8 = 0; var8 <= var4; var8++) {
            cw var9 = var1.a(0.5F + var8 * var5, 0.5F + var8 * var6, 0.5F + var8 * var7);
            if (!this.a(this.l.c(var9))) {
                return var8;
            }
        }

        return -1;
    }

    @Override
    public void e() {
        this.i = 5;
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        this.l = var1;
        this.m = var3;
        this.k = new Random(var2.nextLong());
        if (this.a == 0) {
            this.a = 5 + this.k.nextInt(this.h);
        }

        if (!this.f()) {
            return false;
        }

        this.a();
        this.b();
        this.c();
        this.d();
        return true;
    }

    private boolean f() {
        aju var1 = this.l.c(this.m.b());
        if (var1 != ajz.d && var1 != ajz.c && var1 != ajz.ak) {
            return false;
        }

        int var2 = this.a(this.m, this.m.b(this.a - 1));
        if (var2 == -1) {
            return true;
        }

        if (var2 < 6) {
            return false;
        }

        this.a = var2;
        return true;
    }
}

