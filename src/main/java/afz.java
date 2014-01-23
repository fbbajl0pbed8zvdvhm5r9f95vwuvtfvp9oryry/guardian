public class afz extends agd {
    public afz(int var1, int var2) {
        super(var1, var2, age.k);
        this.b("arrowKnockback");
    }

    @Override
    public int a(int var1) {
        return 12 + (var1 - 1) * 20;
    }

    @Override
    public int b(int var1) {
        return this.a(var1) + 25;
    }

    @Override
    public int b() {
        return 2;
    }
}

