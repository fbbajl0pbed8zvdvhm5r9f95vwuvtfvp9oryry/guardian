public class tz extends ue {
    private ss b;
    private ahn c;
    int a;

    public tz(ss var1) {
        this.b = var1;
        this.c = var1.o;
        this.a(7);
    }

    @Override
    public boolean a() {
        if (this.b.aK().nextInt(this.b.g() ? 50 : 1000) != 0) {
            return false;
        }

        int var1 = py.c(this.b.s);
        int var2 = py.c(this.b.t);
        int var3 = py.c(this.b.u);
        return this.c.c(new cw(var1, var2, var3)) == ajz.H && this.c.g(new cw(var1, var2, var3)) == 1 ? true : this.c.c(new cw(var1, var2 - 1, var3)) == ajz.c;
    }

    @Override
    public void c() {
        this.a = 40;
        this.c.a(this.b, (byte)10);
        this.b.o().h();
    }

    @Override
    public void d() {
        this.a = 0;
    }

    @Override
    public boolean b() {
        return this.a > 0;
    }

    public int f() {
        return this.a;
    }

    @Override
    public void e() {
        this.a = Math.max(0, this.a - 1);
        if (this.a == 4) {
            int var1 = py.c(this.b.s);
            int var2 = py.c(this.b.t);
            int var3 = py.c(this.b.u);
            if (this.c.c(new cw(var1, var2, var3)) == ajz.H) {
                if (this.c.P().b("mobGriefing")) {
                    this.c.a(new cw(var1, var2, var3), false);
                }

                this.b.r();
            } else if (this.c.c(new cw(var1, var2 - 1, var3)) == ajz.c) {
                if (this.c.P().b("mobGriefing")) {
                    this.c.b(2001, new cw(var1, var2 - 1, var3), aju.b(ajz.c));
                    this.c.d(new cw(var1, var2 - 1, var3), ajz.d, 0, 2);
                }

                this.b.r();
            }
        }
    }
}

