public class zt extends zu {
    public zt(ahn var1) {
        super(var1);
    }

    public zt(ahn var1, sr var2) {
        super(var1, var2);
    }

    public zt(ahn var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    protected void a(bbe var1) {
        if (var1.d != null) {
            byte var2 = 0;
            if (var1.d instanceof xy) {
                var2 = 3;
            }

            var1.d.a(ri.a(this, this.i()), var2);
        }

        for (int var3 = 0; var3 < 8; var3++) {
            this.o.a("snowballpoof", this.s, this.t, this.u, 0.0, 0.0, 0.0);
        }

        if (!this.o.C) {
            this.E();
        }
    }
}

