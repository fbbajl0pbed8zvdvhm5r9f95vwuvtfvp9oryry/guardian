public class atw {
    private aju a;
    private int b = 1;
    private int c;
    private int d;

    public atw(int var1, aju var2) {
        this.b = var1;
        this.a = var2;
    }

    public atw(int var1, aju var2, int var3) {
        this(var1, var2);
        this.c = var3;
    }

    public int a() {
        return this.b;
    }

    public aju b() {
        return this.a;
    }

    public int c() {
        return this.c;
    }

    public int d() {
        return this.d;
    }

    public void c(int var1) {
        this.d = var1;
    }

    @Override
    public String toString() {
        String var1 = Integer.toString(aju.b(this.a));
        if (this.b > 1) {
            var1 = this.b + "x" + var1;
        }

        if (this.c > 0) {
            var1 = var1 + ":" + this.c;
        }

        return var1;
    }
}

