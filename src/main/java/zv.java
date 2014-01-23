public class zv extends zu {
    public zv(ahn var1) {
        super(var1);
    }

    public zv(ahn var1, sr var2) {
        super(var1, var2);
    }

    public zv(ahn var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    protected void a(bbe var1) {
        if (var1.d != null) {
            var1.d.a(ri.a(this, this.i()), 0.0F);
        }

        if (!this.o.C && this.Z.nextInt(8) == 0) {
            byte var2 = 1;
            if (this.Z.nextInt(32) == 0) {
                var2 = 4;
            }

            for (int var3 = 0; var3 < var2; var3++) {
                wf var4 = new wf(this.o);
                var4.b(-24000);
                var4.b(this.s, this.t, this.u, this.y, 0.0F);
                this.o.d(var4);
            }
        }

        for (int var5 = 0; var5 < 8; var5++) {
            this.o.a("snowballpoof", this.s, this.t, this.u, 0.0, 0.0, 0.0);
        }

        if (!this.o.C) {
            this.E();
        }
    }
}

