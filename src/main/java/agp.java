public class agp extends agd {
    protected agp(int var1, int var2) {
        super(var1, var2, age.g);
        this.b("knockback");
    }

    @Override
    public int a(int var1) {
        return 5 + 20 * (var1 - 1);
    }

    @Override
    public int b(int var1) {
        return super.a(var1) + 50;
    }

    @Override
    public int b() {
        return 2;
    }
}

