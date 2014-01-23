public class abg extends abk {
    private final abe a;
    private zh b;
    private int c;
    private final agw h;

    public abg(zh var1, agw var2, abe var3, int var4, int var5, int var6) {
        super(var3, var4, var5, var6);
        this.b = var1;
        this.h = var2;
        this.a = var3;
    }

    @Override
    public boolean a(ado var1) {
        return false;
    }

    @Override
    public ado a(int var1) {
        if (this.e()) {
            this.c = this.c + Math.min(var1, this.d().b);
        }

        return super.a(var1);
    }

    @Override
    protected void a(ado var1, int var2) {
        this.c += var2;
        this.b(var1);
    }

    @Override
    protected void b(ado var1) {
        var1.a(this.b.o, this.b, this.c);
        this.c = 0;
    }

    @Override
    public void a(zh var1, ado var2) {
        this.b(var2);
        agx var3 = this.a.k();
        if (var3 != null) {
            ado var4 = this.a.a(0);
            ado var5 = this.a.a(1);
            if (this.a(var3, var4, var5) || this.a(var3, var5, var4)) {
                this.h.a(var3);
                if (var4 != null && var4.b <= 0) {
                    var4 = null;
                }

                if (var5 != null && var5.b <= 0) {
                    var5 = null;
                }

                this.a.a(0, var4);
                this.a.a(1, var5);
            }
        }
    }

    private boolean a(agx var1, ado var2, ado var3) {
        ado var4 = var1.a();
        ado var5 = var1.b();
        if (var2 != null && var2.b() == var4.b()) {
            if (var5 != null && var3 != null && var5.b() == var3.b()) {
                var2.b = var2.b - var4.b;
                var3.b = var3.b - var5.b;
                return true;
            }

            if (var5 == null && var3 == null) {
                var2.b = var2.b - var4.b;
                return true;
            }
        }

        return false;
    }
}

