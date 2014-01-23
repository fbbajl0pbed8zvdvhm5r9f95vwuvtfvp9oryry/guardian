public class agu extends agd {
    protected agu(int var1, int var2) {
        super(var1, var2, age.h);
        this.b("untouching");
    }

    @Override
    public int a(int var1) {
        return 15;
    }

    @Override
    public int b(int var1) {
        return super.a(var1) + 50;
    }

    @Override
    public int b() {
        return 1;
    }

    @Override
    public boolean a(agd var1) {
        return super.a(var1) && var1.A != t.A;
    }

    @Override
    public boolean a(ado var1) {
        return var1.b() == adp.aZ ? true : super.a(var1);
    }
}

