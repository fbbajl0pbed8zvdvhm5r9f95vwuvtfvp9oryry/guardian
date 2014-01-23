public class bbe {
    private cw e;
    public bbf a;
    public de b;
    public bbg c;
    public ru d;

    public bbe(bbg var1, de var2, cw var3) {
        this(bbf.b, var1, var2, var3);
    }

    public bbe(bbg var1, de var2) {
        this(bbf.b, var1, var2, cw.a);
    }

    public bbe(ru var1) {
        this(var1, new bbg(var1.s, var1.t, var1.u));
    }

    public bbe(bbf var1, bbg var2, de var3, cw var4) {
        this.a = var1;
        this.e = var4;
        this.b = var3;
        this.c = new bbg(var2.a, var2.b, var2.c);
    }

    public bbe(ru var1, bbg var2) {
        this.a = bbf.c;
        this.d = var1;
        this.c = var2;
    }

    public cw a() {
        return this.e;
    }

    @Override
    public String toString() {
        return "HitResult{type=" + this.a + ", blockpos=" + this.e + ", f=" + this.b + ", pos=" + this.c + ", entity=" + this.d + '}';
    }
}

