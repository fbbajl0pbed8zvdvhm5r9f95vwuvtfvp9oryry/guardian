public class agr extends agd {
    public agr(int var1, int var2) {
        super(var1, var2, age.f);
        this.b("oxygen");
    }

    @Override
    public int a(int var1) {
        return 10 * var1;
    }

    @Override
    public int b(int var1) {
        return this.a(var1) + 30;
    }

    @Override
    public int b() {
        return 3;
    }
}

