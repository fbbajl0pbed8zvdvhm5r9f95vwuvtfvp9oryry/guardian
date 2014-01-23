public class zx extends zu {
    public zx(ahn var1) {
        super(var1);
    }

    public zx(ahn var1, sr var2) {
        super(var1, var2);
    }

    public zx(ahn var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    protected float g() {
        return 0.07F;
    }

    @Override
    protected float e() {
        return 0.7F;
    }

    @Override
    protected float f() {
        return -20.0F;
    }

    @Override
    protected void a(bbe var1) {
        if (!this.o.C) {
            this.o.b(2002, new cw(this), 0);
            int var2 = 3 + this.o.r.nextInt(5) + this.o.r.nextInt(5);

            while (var2 > 0) {
                int var3 = sm.a(var2);
                var2 -= var3;
                this.o.d(new sm(this.o, this.s, this.t, this.u, var3));
            }

            this.E();
        }
    }
}

