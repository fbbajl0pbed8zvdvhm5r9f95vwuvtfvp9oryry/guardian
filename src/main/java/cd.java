import java.util.Random;

class cd {
    double a;
    double b;

    cd() {
    }

    cd(double var1, double var3) {
        this.a = var1;
        this.b = var3;
    }

    double a(cd var1) {
        double var2 = this.a - var1.a;
        double var4 = this.b - var1.b;
        return Math.sqrt(var2 * var2 + var4 * var4);
    }

    void a() {
        double var1 = this.b();
        this.a /= var1;
        this.b /= var1;
    }

    float b() {
        return py.a(this.a * this.a + this.b * this.b);
    }

    public void b(cd var1) {
        this.a = this.a - var1.a;
        this.b = this.b - var1.b;
    }

    public boolean a(double var1, double var3, double var5, double var7) {
        boolean var9 = false;
        if (this.a < var1) {
            this.a = var1;
            var9 = true;
        } else if (this.a > var5) {
            this.a = var5;
            var9 = true;
        }

        if (this.b < var3) {
            this.b = var3;
            var9 = true;
        } else if (this.b > var7) {
            this.b = var7;
            var9 = true;
        }

        return var9;
    }

    public int a(ahn var1) {
        cw var2 = new cw(this.a, 256.0, this.b);

        while (var2.o() > 0) {
            var2 = var2.b();
            if (var1.c(var2).o() != ayc.a) {
                return var2.o() + 1;
            }
        }

        return 257;
    }

    public boolean b(ahn var1) {
        cw var2 = new cw(this.a, 256.0, this.b);

        while (var2.o() > 0) {
            var2 = var2.b();
            ayc var3 = var1.c(var2).o();
            if (var3 != ayc.a) {
                return !var3.d() && var3 != ayc.o;
            }
        }

        return false;
    }

    public void a(Random var1, double var2, double var4, double var6, double var8) {
        this.a = py.a(var1, var2, var6);
        this.b = py.a(var1, var4, var8);
    }
}

