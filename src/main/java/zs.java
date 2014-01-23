public class zs extends zo {
    public zs(ahn var1) {
        super(var1);
        this.a(0.3125F, 0.3125F);
    }

    public zs(ahn var1, sr var2, double var3, double var5, double var7) {
        super(var1, var2, var3, var5, var7);
        this.a(0.3125F, 0.3125F);
    }

    public zs(ahn var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, var8, var10, var12);
        this.a(0.3125F, 0.3125F);
    }

    @Override
    protected void a(bbe var1) {
        if (!this.o.C) {
            if (var1.d != null) {
                if (!var1.d.N() && var1.d.a(ri.a(this, this.a), 5.0F)) {
                    var1.d.e(5);
                }
            } else {
                cw var2 = var1.a().a(var1.b);
                if (this.o.d(var2)) {
                    this.o.b(var2, ajz.ab);
                }
            }

            this.E();
        }
    }

    @Override
    public boolean U() {
        return false;
    }

    @Override
    public boolean a(ri var1, float var2) {
        return false;
    }
}

