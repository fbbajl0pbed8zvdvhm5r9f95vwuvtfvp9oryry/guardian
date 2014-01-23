public class agv extends agd {
    public agv(int var1, int var2) {
        super(var1, var2, age.f);
        this.b("waterWorker");
    }

    @Override
    public int a(int var1) {
        return 1;
    }

    @Override
    public int b(int var1) {
        return this.a(var1) + 40;
    }

    @Override
    public int b() {
        return 1;
    }
}

