import java.util.List;

public class xg extends xf {
    private int b;
    public long a;
    private int c;

    public xg(ahn var1, double var2, double var4, double var6) {
        super(var1);
        this.b(var2, var4, var6, 0.0F, 0.0F);
        this.b = 2;
        this.a = this.Z.nextLong();
        this.c = this.Z.nextInt(3) + 1;
        if (!var1.C && var1.P().b("doFireTick") && (var1.aa() == qs.c || var1.aa() == qs.d) && var1.a(new cw(this), 10)) {
            cw var8 = new cw(this);
            if (var1.c(var8).o() == ayc.a && ajz.ab.b(var1, var8)) {
                var1.b(var8, ajz.ab);
            }

            for (int var9 = 0; var9 < 4; var9++) {
                cw var10 = var8.a(this.Z.nextInt(3) - 1, this.Z.nextInt(3) - 1, this.Z.nextInt(3) - 1);
                if (var1.c(var10).o() == ayc.a && ajz.ab.b(var1, var10)) {
                    var1.b(var10, ajz.ab);
                }
            }
        }
    }

    @Override
    public void m_() {
        super.m_();
        if (this.b == 2) {
            this.o.a(this.s, this.t, this.u, "ambient.weather.thunder", 10000.0F, 0.8F + this.Z.nextFloat() * 0.2F);
            this.o.a(this.s, this.t, this.u, "random.explode", 2.0F, 0.5F + this.Z.nextFloat() * 0.2F);
        }

        this.b--;
        if (this.b < 0) {
            if (this.c == 0) {
                this.E();
            } else if (this.b < -this.Z.nextInt(10)) {
                this.c--;
                this.b = 1;
                this.a = this.Z.nextLong();
                cw var1 = new cw(this);
                if (!this.o.C && this.o.P().b("doFireTick") && this.o.a(var1, 10) && this.o.c(var1).o() == ayc.a && ajz.ab.b(this.o, var1)) {
                    this.o.b(var1, ajz.ab);
                }
            }
        }

        if (this.b >= 0) {
            if (this.o.C) {
                this.o.c(2);
            } else {
                double var6 = 3.0;
                List var3 = this.o.b(this, new bbd(this.s - var6, this.t - var6, this.u - var6, this.s + var6, this.t + 6.0 + var6, this.u + var6));

                for (int var4 = 0; var4 < var3.size(); var4++) {
                    ru var5 = (ru)var3.get(var4);
                    var5.a(this);
                }
            }
        }
    }

    @Override
    protected void c() {
    }

    @Override
    protected void a(ea var1) {
    }

    @Override
    protected void b(ea var1) {
    }
}

