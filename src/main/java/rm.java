public class rm extends rp {
    protected rm(int var1, boolean var2, int var3) {
        super(var1, var2, var3);
    }

    @Override
    public double a(int var1, tf var2) {
        return this.H == rp.t.H ? -0.5F * (var1 + 1) : 1.3 * (var1 + 1);
    }
}

