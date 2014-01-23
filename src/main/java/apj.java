public class apj extends ajp {
    private final int a;

    protected apj(String var1, ayc var2, int var3) {
        super(var1, var2);
        this.a = var3;
    }

    @Override
    protected int d(ahn var1, cw var2) {
        int var3 = Math.min(var1.a(ru.class, this.a(var2)).size(), this.a);
        if (var3 <= 0) {
            return 0;
        }

        float var4 = (float)Math.min(this.a, var3) / this.a;
        return py.f(var4 * 15.0F);
    }

    @Override
    protected int c(int var1) {
        return var1;
    }

    @Override
    protected int d(int var1) {
        return var1;
    }

    @Override
    public int a(ahn var1) {
        return 10;
    }
}

