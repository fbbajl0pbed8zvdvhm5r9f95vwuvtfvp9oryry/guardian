public abstract class sn extends ss {
    public sn(ahn var1) {
        super(var1);
    }

    @Override
    public void e(float var1, float var2) {
    }

    @Override
    protected void a(double var1, boolean var3, aju var4, cw var5) {
    }

    @Override
    public void f(float var1, float var2) {
        if (this.P()) {
            this.a(var1, var2, 0.02F);
            this.d(this.v, this.w, this.x);
            this.v *= 0.8F;
            this.w *= 0.8F;
            this.x *= 0.8F;
        } else if (this.S()) {
            this.a(var1, var2, 0.02F);
            this.d(this.v, this.w, this.x);
            this.v *= 0.5;
            this.w *= 0.5;
            this.x *= 0.5;
        } else {
            float var3 = 0.91F;
            if (this.D) {
                var3 = this.o.c(new cw(py.c(this.s), py.c(this.C.b) - 1, py.c(this.u))).K * 0.91F;
            }

            float var4 = 0.16277136F / (var3 * var3 * var3);
            this.a(var1, var2, this.D ? 0.1F * var4 : 0.02F);
            var3 = 0.91F;
            if (this.D) {
                var3 = this.o.c(new cw(py.c(this.s), py.c(this.C.b) - 1, py.c(this.u))).K * 0.91F;
            }

            this.d(this.v, this.w, this.x);
            this.v *= var3;
            this.w *= var3;
            this.x *= var3;
        }

        this.aE = this.aF;
        double var9 = this.s - this.p;
        double var5 = this.u - this.r;
        float var7 = py.a(var9 * var9 + var5 * var5) * 4.0F;
        if (var7 > 1.0F) {
            var7 = 1.0F;
        }

        this.aF = this.aF + (var7 - this.aF) * 0.4F;
        this.aG = this.aG + this.aF;
    }

    @Override
    public boolean h_() {
        return false;
    }
}

