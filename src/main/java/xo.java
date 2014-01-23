public class xo extends xk {
    private final agz a = new xp(this);
    private int b = 0;

    public xo(ahn var1) {
        super(var1);
    }

    public xo(ahn var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    protected void c() {
        super.c();
        this.C().a(23, "");
        this.C().a(24, "");
    }

    @Override
    protected void a(ea var1) {
        super.a(var1);
        this.a.b(var1);
        this.C().b(23, this.e().j());
        this.C().b(24, fw.a(this.e().i()));
    }

    @Override
    protected void b(ea var1) {
        super.b(var1);
        this.a.a(var1);
    }

    @Override
    public xm r() {
        return xm.g;
    }

    @Override
    public aju t() {
        return ajz.bI;
    }

    public agz e() {
        return this.a;
    }

    @Override
    public void a(int var1, int var2, int var3, boolean var4) {
        if (var4 && this.aa - this.b >= 4) {
            this.e().a(this.o);
            this.b = this.aa;
        }
    }

    @Override
    public boolean c(zh var1) {
        if (this.o.C) {
            var1.a(this.e());
        }

        return super.c(var1);
    }

    @Override
    public void i(int var1) {
        super.i(var1);
        if (var1 == 24) {
            try {
                this.a.b(fw.a(this.C().e(24)));
            } catch (Throwable var3) {
            }
        } else if (var1 == 23) {
            this.a.a(this.C().e(23));
        }
    }
}

