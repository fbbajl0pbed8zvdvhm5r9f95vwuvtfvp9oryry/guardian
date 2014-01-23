public class afw extends agd {
    public afw(int var1, int var2) {
        super(var1, var2, age.k);
        this.b("arrowDamage");
    }

    @Override
    public int a(int var1) {
        return 1 + (var1 - 1) * 10;
    }

    @Override
    public int b(int var1) {
        return this.a(var1) + 15;
    }

    @Override
    public int b() {
        return 5;
    }
}

