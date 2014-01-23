public class agc extends agd {
    protected agc(int var1, int var2) {
        super(var1, var2, age.h);
        this.b("digging");
    }

    @Override
    public int a(int var1) {
        return 1 + 10 * (var1 - 1);
    }

    @Override
    public int b(int var1) {
        return super.a(var1) + 50;
    }

    @Override
    public int b() {
        return 5;
    }

    @Override
    public boolean a(ado var1) {
        return var1.b() == adp.aZ ? true : super.a(var1);
    }
}

