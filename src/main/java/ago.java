public class ago extends agd {
    protected ago(int var1, int var2, age var3) {
        super(var1, var2, var3);
        this.b("fishingSpeed");
    }

    @Override
    public int a(int var1) {
        return 15 + (var1 - 1) * 9;
    }

    @Override
    public int b(int var1) {
        return super.a(var1) + 50;
    }

    @Override
    public int b() {
        return 3;
    }
}

