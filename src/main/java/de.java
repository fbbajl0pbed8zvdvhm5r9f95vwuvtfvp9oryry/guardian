import java.util.Random;

public enum de {
    a(0, 1, -1, "Down", dh.b, dg.b),
    b(1, 0, -1, "Up", dh.a, dg.b),
    c(2, 3, 2, "North", dh.b, dg.c),
    d(3, 2, 0, "South", dh.a, dg.c),
    e(4, 5, 1, "West", dh.b, dg.a),
    f(5, 4, 3, "East", dh.a, dg.a);

    private final int g;
    private final int h;
    private final int i;
    private final String j;
    private final dg k;
    private final dh l;
    private static final de[] m = new de[6];
    private static final de[] n = new de[4];

    de(int var3, int var4, int var5, String var6, dh var7, dg var8) {
        this.g = var3;
        this.i = var5;
        this.h = var4;
        this.j = var6;
        this.k = var8;
        this.l = var7;
    }

    public int a() {
        return this.g;
    }

    public int b() {
        return this.i;
    }

    public de c() {
        return a(this.h);
    }

    public de d() {
        switch (this) {
            case c:
                return f;
            case f:
                return d;
            case d:
                return e;
            case e:
                return c;
            default:
                throw new IllegalStateException("Unable to get CW facing of " + this);
        }
    }

    public de e() {
        switch (this) {
            case c:
                return e;
            case f:
                return c;
            case d:
                return f;
            case e:
                return d;
            default:
                throw new IllegalStateException("Unable to get CCW facing of " + this);
        }
    }

    public int f() {
        return this.k == dg.a ? this.l.a() : 0;
    }

    public int g() {
        return this.k == dg.b ? this.l.a() : 0;
    }

    public int h() {
        return this.k == dg.c ? this.l.a() : 0;
    }

    public dg j() {
        return this.k;
    }

    public static de a(int var0) {
        return m[py.a(var0 % m.length)];
    }

    public static de b(int var0) {
        return n[py.a(var0 % n.length)];
    }

    public static de a(double var0) {
        return b(py.c(var0 / 90.0 + 0.5) & 3);
    }

    public static de a(Random var0) {
        return values()[var0.nextInt(values().length)];
    }

    @Override
    public String toString() {
        return this.j + " (" + this.l + " " + this.k + ")";
    }

    static {
        for (de var3 : values()) {
            m[var3.g] = var3;
            if (var3.j().c()) {
                n[var3.i] = var3;
            }
        }
    }
}

