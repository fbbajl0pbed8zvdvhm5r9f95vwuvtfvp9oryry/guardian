public class cw extends du {
    public static final cw a = new cw(0, 0, 0);
    private static final int f = 1 + py.c(py.b(30000000));
    private static final int g = f;
    private static final int h = 64 - f - g;
    private static final int i = 0 + g;
    private static final int j = i + h;
    private static final long k = (1L << f) - 1L;
    private static final long l = (1L << h) - 1L;
    private static final long m = (1L << g) - 1L;

    public cw(int var1, int var2, int var3) {
        super(var1, var2, var3);
    }

    public cw(double var1, double var3, double var5) {
        super(var1, var3, var5);
    }

    public cw(ru var1) {
        this(var1.s, var1.t, var1.u);
    }

    public cw(bbg var1) {
        this(var1.a, var1.b, var1.c);
    }

    public cw(du var1) {
        this(var1.n(), var1.o(), var1.p());
    }

    public cw a(double var1, double var3, double var5) {
        return new cw(this.c + var1, this.d + var3, this.e + var5);
    }

    public cw a(int var1, int var2, int var3) {
        return new cw(this.c + var1, this.d + var2, this.e + var3);
    }

    public cw a(du var1) {
        return new cw(this.c + var1.n(), this.d + var1.o(), this.e + var1.p());
    }

    public cw a(int var1) {
        return new cw(this.c * var1, this.d * var1, this.e * var1);
    }

    public cw a() {
        return this.b(1);
    }

    public cw b(int var1) {
        return this.a(de.b, var1);
    }

    public cw b() {
        return this.c(1);
    }

    public cw c(int var1) {
        return this.a(de.a, var1);
    }

    public cw c() {
        return this.d(1);
    }

    public cw d(int var1) {
        return this.a(de.c, var1);
    }

    public cw d() {
        return this.e(1);
    }

    public cw e(int var1) {
        return this.a(de.d, var1);
    }

    public cw e() {
        return this.f(1);
    }

    public cw f(int var1) {
        return this.a(de.e, var1);
    }

    public cw f() {
        return this.g(1);
    }

    public cw g(int var1) {
        return this.a(de.f, var1);
    }

    public cw a(de var1) {
        return this.a(var1, 1);
    }

    public cw a(de var1, int var2) {
        return new cw(this.n() + var1.f() * var2, this.o() + var1.g() * var2, this.p() + var1.h() * var2);
    }

    public cw a(dg var1, int var2) {
        int var3 = var1 == dg.a ? var2 : 0;
        int var4 = var1 == dg.b ? var2 : 0;
        int var5 = var1 == dg.c ? var2 : 0;
        return new cw(this.n() + var3, this.o() + var4, this.p() + var5);
    }

    public long g() {
        return (this.c & k) << j | (this.d & l) << i | (this.e & m) << 0;
    }

    public static cw a(long var0) {
        int var2 = (int)(var0 << 64 - j - f >> 64 - f);
        int var3 = (int)(var0 << 64 - i - h >> 64 - h);
        int var4 = (int)(var0 << 64 - g >> 64 - g);
        return new cw(var2, var3, var4);
    }
}

