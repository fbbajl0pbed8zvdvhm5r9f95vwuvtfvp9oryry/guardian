public class vx {
    private final cw a;
    private final cw b;
    private final de c;
    private int d;
    private boolean e;
    private int f;

    public vx(cw var1, int var2, int var3, int var4) {
        this(var1, a(var2, var3), var4);
    }

    private static de a(int var0, int var1) {
        if (var0 < 0) {
            return de.e;
        } else if (var0 > 0) {
            return de.f;
        } else {
            return var1 < 0 ? de.c : de.d;
        }
    }

    public vx(cw var1, de var2, int var3) {
        this.a = var1;
        this.c = var2;
        this.b = var1.a(var2, 2);
        this.d = var3;
    }

    public int b(int var1, int var2, int var3) {
        return (int)this.a.c(var1, var2, var3);
    }

    public int a(cw var1) {
        return (int)var1.e(this.d());
    }

    public int b(cw var1) {
        return (int)this.b.e(var1);
    }

    public boolean c(cw var1) {
        int var2 = var1.n() - this.a.n();
        int var3 = var1.p() - this.a.o();
        return var2 * this.c.f() + var3 * this.c.h() >= 0;
    }

    public void a() {
        this.f = 0;
    }

    public void b() {
        this.f++;
    }

    public int c() {
        return this.f;
    }

    public cw d() {
        return this.a;
    }

    public cw e() {
        return this.b;
    }

    public int f() {
        return this.c.f() * 2;
    }

    public int g() {
        return this.c.h() * 2;
    }

    public int h() {
        return this.d;
    }

    public void a(int var1) {
        this.d = var1;
    }

    public boolean i() {
        return this.e;
    }

    public void a(boolean var1) {
        this.e = var1;
    }
}

