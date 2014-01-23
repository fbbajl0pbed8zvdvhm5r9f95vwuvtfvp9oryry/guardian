import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class bbg {
    public final double a;
    public final double b;
    public final double c;

    public bbg(double var1, double var3, double var5) {
        if (var1 == -0.0) {
            var1 = 0.0;
        }

        if (var3 == -0.0) {
            var3 = 0.0;
        }

        if (var5 == -0.0) {
            var5 = 0.0;
        }

        this.a = var1;
        this.b = var3;
        this.c = var5;
    }

    @Environment(EnvType.CLIENT)
    public bbg a(bbg var1) {
        return new bbg(var1.a - this.a, var1.b - this.b, var1.c - this.c);
    }

    public bbg a() {
        double var1 = py.a(this.a * this.a + this.b * this.b + this.c * this.c);
        return var1 < 1.0E-4 ? new bbg(0.0, 0.0, 0.0) : new bbg(this.a / var1, this.b / var1, this.c / var1);
    }

    public double b(bbg var1) {
        return this.a * var1.a + this.b * var1.b + this.c * var1.c;
    }

    @Environment(EnvType.CLIENT)
    public bbg c(bbg var1) {
        return new bbg(this.b * var1.c - this.c * var1.b, this.c * var1.a - this.a * var1.c, this.a * var1.b - this.b * var1.a);
    }

    public bbg d(bbg var1) {
        return this.a(var1.a, var1.b, var1.c);
    }

    public bbg a(double var1, double var3, double var5) {
        return this.b(-var1, -var3, -var5);
    }

    public bbg e(bbg var1) {
        return this.b(var1.a, var1.b, var1.c);
    }

    public bbg b(double var1, double var3, double var5) {
        return new bbg(this.a + var1, this.b + var3, this.c + var5);
    }

    public double f(bbg var1) {
        double var2 = var1.a - this.a;
        double var4 = var1.b - this.b;
        double var6 = var1.c - this.c;
        return py.a(var2 * var2 + var4 * var4 + var6 * var6);
    }

    public double g(bbg var1) {
        double var2 = var1.a - this.a;
        double var4 = var1.b - this.b;
        double var6 = var1.c - this.c;
        return var2 * var2 + var4 * var4 + var6 * var6;
    }

    public double c(double var1, double var3, double var5) {
        double var7 = var1 - this.a;
        double var9 = var3 - this.b;
        double var11 = var5 - this.c;
        return var7 * var7 + var9 * var9 + var11 * var11;
    }

    public double b() {
        return py.a(this.a * this.a + this.b * this.b + this.c * this.c);
    }

    public bbg a(bbg var1, double var2) {
        double var4 = var1.a - this.a;
        double var6 = var1.b - this.b;
        double var8 = var1.c - this.c;
        if (var4 * var4 < 1.0E-7F) {
            return null;
        }

        double var10 = (var2 - this.a) / var4;
        return !(var10 < 0.0) && !(var10 > 1.0) ? new bbg(this.a + var4 * var10, this.b + var6 * var10, this.c + var8 * var10) : null;
    }

    public bbg b(bbg var1, double var2) {
        double var4 = var1.a - this.a;
        double var6 = var1.b - this.b;
        double var8 = var1.c - this.c;
        if (var6 * var6 < 1.0E-7F) {
            return null;
        }

        double var10 = (var2 - this.b) / var6;
        return !(var10 < 0.0) && !(var10 > 1.0) ? new bbg(this.a + var4 * var10, this.b + var6 * var10, this.c + var8 * var10) : null;
    }

    public bbg c(bbg var1, double var2) {
        double var4 = var1.a - this.a;
        double var6 = var1.b - this.b;
        double var8 = var1.c - this.c;
        if (var8 * var8 < 1.0E-7F) {
            return null;
        }

        double var10 = (var2 - this.c) / var8;
        return !(var10 < 0.0) && !(var10 > 1.0) ? new bbg(this.a + var4 * var10, this.b + var6 * var10, this.c + var8 * var10) : null;
    }

    @Override
    public String toString() {
        return "(" + this.a + ", " + this.b + ", " + this.c + ")";
    }

    public bbg a(float var1) {
        float var2 = py.b(var1);
        float var3 = py.a(var1);
        double var4 = this.a;
        double var6 = this.b * var2 + this.c * var3;
        double var8 = this.c * var2 - this.b * var3;
        return new bbg(var4, var6, var8);
    }

    public bbg b(float var1) {
        float var2 = py.b(var1);
        float var3 = py.a(var1);
        double var4 = this.a * var2 + this.c * var3;
        double var6 = this.b;
        double var8 = this.c * var2 - this.a * var3;
        return new bbg(var4, var6, var8);
    }

    @Environment(EnvType.CLIENT)
    public bbg c(float var1) {
        float var2 = py.b(var1);
        float var3 = py.a(var1);
        double var4 = this.a * var2 + this.b * var3;
        double var6 = this.b * var2 - this.a * var3;
        double var8 = this.c;
        return new bbg(var4, var6, var8);
    }
}

