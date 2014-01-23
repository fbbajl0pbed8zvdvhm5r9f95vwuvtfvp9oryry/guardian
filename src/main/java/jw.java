public enum jw {
    a(0),
    b(1),
    c(2),
    d(3),
    e(4),
    f(5);

    private static final pq g = new pq();
    private final int h;

    jw(int var3) {
        this.h = var3;
    }

    public static jw a(int var0) {
        return (jw)g.a(var0);
    }

    static {
        for (jw var3 : values()) {
            g.a(var3.h, var3);
        }
    }
}

