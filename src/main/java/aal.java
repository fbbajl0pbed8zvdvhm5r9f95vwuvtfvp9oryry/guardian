class aal extends abk {
    private zh a;

    public aal(zh var1, qq var2, int var3, int var4, int var5) {
        super(var2, var3, var4, var5);
        this.a = var1;
    }

    @Override
    public boolean a(ado var1) {
        return b_(var1);
    }

    @Override
    public int a() {
        return 1;
    }

    @Override
    public void a(zh var1, ado var2) {
        if (var2.b() == adp.bn && var2.k() > 0) {
            this.a.a(ot.B, 1);
        }

        super.a(var1, var2);
    }

    public static boolean b_(ado var0) {
        return var0 != null && (var0.b() == adp.bn || var0.b() == adp.bo);
    }
}

