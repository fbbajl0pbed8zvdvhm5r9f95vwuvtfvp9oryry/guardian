import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class wy extends ru {
    public int a;
    public int b;

    public wy(ahn var1) {
        super(var1);
        this.k = true;
        this.a(2.0F, 2.0F);
        this.L = this.N / 2.0F;
        this.b = 5;
        this.a = this.Z.nextInt(100000);
    }

    @Environment(EnvType.CLIENT)
    public wy(ahn var1, double var2, double var4, double var6) {
        this(var1);
        this.b(var2, var4, var6);
    }

    @Override
    protected boolean f_() {
        return false;
    }

    @Override
    protected void c() {
        this.af.a(8, Integer.valueOf(this.b));
    }

    @Override
    public void m_() {
        this.p = this.s;
        this.q = this.t;
        this.r = this.u;
        this.a++;
        this.af.b(8, this.b);
        int var1 = py.c(this.s);
        int var2 = py.c(this.t);
        int var3 = py.c(this.u);
        if (this.o.s instanceof aru && this.o.c(new cw(var1, var2, var3)) != ajz.ab) {
            this.o.b(new cw(var1, var2, var3), ajz.ab);
        }
    }

    @Override
    protected void b(ea var1) {
    }

    @Override
    protected void a(ea var1) {
    }

    @Override
    public boolean U() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float Z() {
        return 0.0F;
    }

    @Override
    public boolean a(ri var1, float var2) {
        if (this.b(var1)) {
            return false;
        }

        if (!this.K && !this.o.C) {
            this.b = 0;
            if (this.b <= 0) {
                this.E();
                if (!this.o.C) {
                    this.o.a(null, this.s, this.t, this.u, 6.0F, true);
                }
            }
        }

        return true;
    }
}

