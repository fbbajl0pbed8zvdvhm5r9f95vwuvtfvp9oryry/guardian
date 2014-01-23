public class aqj extends app {
    private final ahc a = new aqk(this);

    @Override
    public void a(ea var1) {
        super.a(var1);
        this.a.a(var1);
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        this.a.b(var1);
    }

    @Override
    public void n() {
        this.a.c();
        super.n();
    }

    @Override
    public gf s() {
        ea var1 = new ea();
        this.b(var1);
        var1.o("SpawnPotentials");
        return new gs(this.c, 1, var1);
    }

    @Override
    public boolean d(int var1, int var2) {
        return this.a.b(var1) ? true : super.d(var1, var2);
    }

    public ahc a() {
        return this.a;
    }
}

