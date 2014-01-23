public class rl extends rp {
    protected rl(int var1, boolean var2, int var3) {
        super(var1, var2, var3);
    }

    @Override
    public void a(sr var1, th var2, int var3) {
        var1.l(var1.bv() - 4 * (var3 + 1));
        super.a(var1, var2, var3);
    }

    @Override
    public void b(sr var1, th var2, int var3) {
        var1.l(var1.bv() + 4 * (var3 + 1));
        super.b(var1, var2, var3);
    }
}

