public class bbd {
    public final double a;
    public final double b;
    public final double c;
    public final double d;
    public final double e;
    public final double f;

    public bbd(double var1, double var3, double var5, double var7, double var9, double var11) {
        this.a = var1;
        this.b = var3;
        this.c = var5;
        this.d = var7;
        this.e = var9;
        this.f = var11;
    }

    public bbd a(double var1, double var3, double var5) {
        double var7 = this.a;
        double var9 = this.b;
        double var11 = this.c;
        double var13 = this.d;
        double var15 = this.e;
        double var17 = this.f;
        if (var1 < 0.0) {
            var7 += var1;
        } else if (var1 > 0.0) {
            var13 += var1;
        }

        if (var3 < 0.0) {
            var9 += var3;
        } else if (var3 > 0.0) {
            var15 += var3;
        }

        if (var5 < 0.0) {
            var11 += var5;
        } else if (var5 > 0.0) {
            var17 += var5;
        }

        return new bbd(var7, var9, var11, var13, var15, var17);
    }

    public bbd b(double var1, double var3, double var5) {
        double var7 = this.a - var1;
        double var9 = this.b - var3;
        double var11 = this.c - var5;
        double var13 = this.d + var1;
        double var15 = this.e + var3;
        double var17 = this.f + var5;
        return new bbd(var7, var9, var11, var13, var15, var17);
    }

    public bbd a(bbd var1) {
        double var2 = Math.min(this.a, var1.a);
        double var4 = Math.min(this.b, var1.b);
        double var6 = Math.min(this.c, var1.c);
        double var8 = Math.max(this.d, var1.d);
        double var10 = Math.max(this.e, var1.e);
        double var12 = Math.max(this.f, var1.f);
        return new bbd(var2, var4, var6, var8, var10, var12);
    }

    public bbd c(double var1, double var3, double var5) {
        return new bbd(this.a + var1, this.b + var3, this.c + var5, this.d + var1, this.e + var3, this.f + var5);
    }

    public double a(bbd var1, double var2) {
        if (!(var1.e <= this.b) && !(var1.b >= this.e) && !(var1.f <= this.c) && !(var1.c >= this.f)) {
            if (var2 > 0.0 && var1.d <= this.a) {
                double var6 = this.a - var1.d;
                if (var6 < var2) {
                    var2 = var6;
                }
            } else if (var2 < 0.0 && var1.a >= this.d) {
                double var4 = this.d - var1.a;
                if (var4 > var2) {
                    var2 = var4;
                }
            }

            return var2;
        } else {
            return var2;
        }
    }

    public double b(bbd var1, double var2) {
        if (!(var1.d <= this.a) && !(var1.a >= this.d) && !(var1.f <= this.c) && !(var1.c >= this.f)) {
            if (var2 > 0.0 && var1.e <= this.b) {
                double var6 = this.b - var1.e;
                if (var6 < var2) {
                    var2 = var6;
                }
            } else if (var2 < 0.0 && var1.b >= this.e) {
                double var4 = this.e - var1.b;
                if (var4 > var2) {
                    var2 = var4;
                }
            }

            return var2;
        } else {
            return var2;
        }
    }

    public double c(bbd var1, double var2) {
        if (!(var1.d <= this.a) && !(var1.a >= this.d) && !(var1.e <= this.b) && !(var1.b >= this.e)) {
            if (var2 > 0.0 && var1.f <= this.c) {
                double var6 = this.c - var1.f;
                if (var6 < var2) {
                    var2 = var6;
                }
            } else if (var2 < 0.0 && var1.c >= this.f) {
                double var4 = this.f - var1.c;
                if (var4 > var2) {
                    var2 = var4;
                }
            }

            return var2;
        } else {
            return var2;
        }
    }

    public boolean b(bbd var1) {
        if (var1.d <= this.a || var1.a >= this.d) {
            return false;
        } else {
            return var1.e <= this.b || var1.b >= this.e ? false : !(var1.f <= this.c) && !(var1.c >= this.f);
        }
    }

    public boolean a(bbg var1) {
        if (var1.a <= this.a || var1.a >= this.d) {
            return false;
        } else {
            return var1.b <= this.b || var1.b >= this.e ? false : !(var1.c <= this.c) && !(var1.c >= this.f);
        }
    }

    public double a() {
        double var1 = this.d - this.a;
        double var3 = this.e - this.b;
        double var5 = this.f - this.c;
        return (var1 + var3 + var5) / 3.0;
    }

    public bbd d(double var1, double var3, double var5) {
        double var7 = this.a + var1;
        double var9 = this.b + var3;
        double var11 = this.c + var5;
        double var13 = this.d - var1;
        double var15 = this.e - var3;
        double var17 = this.f - var5;
        return new bbd(var7, var9, var11, var13, var15, var17);
    }

    public bbe a(bbg var1, bbg var2) {
        bbg var3 = var1.a(var2, this.a);
        bbg var4 = var1.a(var2, this.d);
        bbg var5 = var1.b(var2, this.b);
        bbg var6 = var1.b(var2, this.e);
        bbg var7 = var1.c(var2, this.c);
        bbg var8 = var1.c(var2, this.f);
        if (!this.b(var3)) {
            var3 = null;
        }

        if (!this.b(var4)) {
            var4 = null;
        }

        if (!this.c(var5)) {
            var5 = null;
        }

        if (!this.c(var6)) {
            var6 = null;
        }

        if (!this.d(var7)) {
            var7 = null;
        }

        if (!this.d(var8)) {
            var8 = null;
        }

        bbg var9 = null;
        if (var3 != null) {
            var9 = var3;
        }

        if (var4 != null && (var9 == null || var1.g(var4) < var1.g(var9))) {
            var9 = var4;
        }

        if (var5 != null && (var9 == null || var1.g(var5) < var1.g(var9))) {
            var9 = var5;
        }

        if (var6 != null && (var9 == null || var1.g(var6) < var1.g(var9))) {
            var9 = var6;
        }

        if (var7 != null && (var9 == null || var1.g(var7) < var1.g(var9))) {
            var9 = var7;
        }

        if (var8 != null && (var9 == null || var1.g(var8) < var1.g(var9))) {
            var9 = var8;
        }

        if (var9 == null) {
            return null;
        }

        de var10 = null;
        if (var9 == var3) {
            var10 = de.e;
        } else if (var9 == var4) {
            var10 = de.f;
        } else if (var9 == var5) {
            var10 = de.a;
        } else if (var9 == var6) {
            var10 = de.b;
        } else if (var9 == var7) {
            var10 = de.c;
        } else {
            var10 = de.d;
        }

        return new bbe(var9, var10);
    }

    private boolean b(bbg var1) {
        return var1 == null ? false : var1.b >= this.b && var1.b <= this.e && var1.c >= this.c && var1.c <= this.f;
    }

    private boolean c(bbg var1) {
        return var1 == null ? false : var1.a >= this.a && var1.a <= this.d && var1.c >= this.c && var1.c <= this.f;
    }

    private boolean d(bbg var1) {
        return var1 == null ? false : var1.a >= this.a && var1.a <= this.d && var1.b >= this.b && var1.b <= this.e;
    }

    @Override
    public String toString() {
        return "box[" + this.a + ", " + this.b + ", " + this.c + " -> " + this.d + ", " + this.e + ", " + this.f + "]";
    }
}

