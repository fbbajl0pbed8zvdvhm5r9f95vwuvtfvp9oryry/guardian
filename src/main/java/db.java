public class db extends ds {
    private final Object a;

    public db(Object var1) {
        this.a = var1;
    }

    @Override
    public Object a(Object var1) {
        Object var2 = super.a(var1);
        return var2 == null ? this.a : var2;
    }
}

