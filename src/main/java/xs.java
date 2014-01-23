import java.util.List;

public class xs extends xq implements aqg {
    private boolean a = true;
    private int b = -1;

    public xs(ahn var1) {
        super(var1);
    }

    public xs(ahn var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    public xm r() {
        return xm.f;
    }

    @Override
    public aju t() {
        return ajz.bZ;
    }

    @Override
    public int x() {
        return 1;
    }

    @Override
    public int k_() {
        return 5;
    }

    @Override
    public boolean c(zh var1) {
        if (!this.o.C) {
            var1.a(this);
        }

        return true;
    }

    @Override
    public void a(int var1, int var2, int var3, boolean var4) {
        boolean var5 = !var4;
        if (var5 != this.aF()) {
            this.f(var5);
        }
    }

    public boolean aF() {
        return this.a;
    }

    public void f(boolean var1) {
        this.a = var1;
    }

    @Override
    public ahn aG() {
        return this.o;
    }

    @Override
    public double aH() {
        return this.s;
    }

    @Override
    public double aI() {
        return this.t;
    }

    @Override
    public double aJ() {
        return this.u;
    }

    @Override
    public void m_() {
        super.m_();
        if (!this.o.C && this.aa() && this.aF()) {
            this.b--;
            if (!this.aL()) {
                this.o(0);
                if (this.aK()) {
                    this.o(4);
                    this.f();
                }
            }
        }
    }

    public boolean aK() {
        if (aqh.a(this)) {
            return true;
        }

        List var1 = this.o.a(xj.class, this.C.b(0.25, 0.0, 0.25), sf.f);
        if (var1.size() > 0) {
            aqh.a(this, (xj)var1.get(0));
        }

        return false;
    }

    @Override
    public void a(ri var1) {
        super.a(var1);
        this.a(adm.a(ajz.bZ), 1, 0.0F);
    }

    @Override
    protected void b(ea var1) {
        super.b(var1);
        var1.a("TransferCooldown", this.b);
    }

    @Override
    protected void a(ea var1) {
        super.a(var1);
        this.b = var1.f("TransferCooldown");
    }

    public void o(int var1) {
        this.b = var1;
    }

    public boolean aL() {
        return this.b > 0;
    }

    @Override
    public String m() {
        return "minecraft:hopper";
    }

    @Override
    public aac a(zf var1) {
        return new aax(var1, this);
    }
}

