public abstract class tg implements td {
    private final String a;
    private final double b;
    private boolean c;

    protected tg(String var1, double var2) {
        this.a = var1;
        this.b = var2;
        if (var1 == null) {
            throw new IllegalArgumentException("Name cannot be null!");
        }
    }

    @Override
    public String a() {
        return this.a;
    }

    @Override
    public double b() {
        return this.b;
    }

    @Override
    public boolean c() {
        return this.c;
    }

    public tg a(boolean var1) {
        this.c = var1;
        return this;
    }

    @Override
    public int hashCode() {
        return this.a.hashCode();
    }
}

