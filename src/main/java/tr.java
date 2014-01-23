public class tr {
    private ss a;
    private double b;
    private double c;
    private double d;
    private double e;
    private boolean f;

    public tr(ss var1) {
        this.a = var1;
        this.b = var1.s;
        this.c = var1.t;
        this.d = var1.u;
    }

    public boolean a() {
        return this.f;
    }

    public double b() {
        return this.e;
    }

    public void a(double var1, double var3, double var5, double var7) {
        this.b = var1;
        this.c = var3;
        this.d = var5;
        this.e = var7;
        this.f = true;
    }

    public void c() {
        this.a.m(0.0F);
        if (this.f) {
            this.f = false;
            int var1 = py.c(this.a.C.b + 0.5);
            double var2 = this.b - this.a.s;
            double var4 = this.d - this.a.u;
            double var6 = this.c - var1;
            double var8 = var2 * var2 + var6 * var6 + var4 * var4;
            if (!(var8 < 2.5000003E-7F)) {
                float var10 = (float)(Math.atan2(var4, var2) * 180.0 / (float) Math.PI) - 90.0F;
                this.a.y = this.a(this.a.y, var10, 30.0F);
                this.a.h((float)(this.e * this.a.a(yk.d).e()));
                if (var6 > 0.0 && var2 * var2 + var4 * var4 < 1.0) {
                    this.a.n().a();
                }
            }
        }
    }

    private float a(float var1, float var2, float var3) {
        float var4 = py.g(var2 - var1);
        if (var4 > var3) {
            var4 = var3;
        }

        if (var4 < -var3) {
            var4 = -var3;
        }

        return var1 + var4;
    }
}

