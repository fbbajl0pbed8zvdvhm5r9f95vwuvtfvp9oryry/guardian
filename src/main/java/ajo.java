public abstract class ajo extends aju implements aln {
    protected ajo(ayc var1) {
        super(var1);
        this.A = true;
    }

    @Override
    public void a(ahn var1, cw var2, aju var3, int var4) {
        super.a(var1, var2, var3, var4);
        var1.s(var2);
    }

    @Override
    public boolean a(ahn var1, cw var2, int var3, int var4) {
        super.a(var1, var2, var3, var4);
        app var5 = var1.r(var2);
        return var5 != null ? var5.d(var3, var4) : false;
    }
}

