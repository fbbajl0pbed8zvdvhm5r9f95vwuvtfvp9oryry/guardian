public class adi extends adm {
    public final int a = 32;
    private final int b;
    private final float c;
    private final boolean d;
    private boolean m;
    private int n;
    private int o;
    private int p;
    private float q;

    public adi(int var1, float var2, boolean var3) {
        this.b = var1;
        this.d = var3;
        this.c = var2;
        this.a(ace.h);
    }

    public adi(int var1, boolean var2) {
        this(var1, 0.6F, var2);
    }

    @Override
    public ado b(ado var1, ahn var2, zh var3) {
        var1.b--;
        var3.bS().a(this, var1);
        var2.a((ru)var3, "random.burp", 0.5F, var2.r.nextFloat() * 0.1F + 0.9F);
        this.c(var1, var2, var3);
        return var1;
    }

    protected void c(ado var1, ahn var2, zh var3) {
        if (!var2.C && this.n > 0 && var2.r.nextFloat() < this.q) {
            var3.c(new rq(this.n, this.o * 20, this.p));
        }
    }

    @Override
    public int d_(ado var1) {
        return 32;
    }

    @Override
    public aes d(ado var1) {
        return aes.b;
    }

    @Override
    public ado a(ado var1, ahn var2, zh var3) {
        if (var3.g(this.m)) {
            var3.a(var1, this.d_(var1));
        }

        return var1;
    }

    public int g(ado var1) {
        return this.b;
    }

    public float h(ado var1) {
        return this.c;
    }

    public boolean i() {
        return this.d;
    }

    public adi a(int var1, int var2, int var3, float var4) {
        this.n = var1;
        this.o = var2;
        this.p = var3;
        this.q = var4;
        return this;
    }

    public adi j() {
        this.m = true;
        return this;
    }
}

