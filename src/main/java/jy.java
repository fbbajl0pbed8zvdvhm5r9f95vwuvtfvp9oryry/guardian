public enum jy {
    a(0),
    b(1),
    c(2),
    d(3),
    e(4),
    f(5),
    g(6);

    private static final pq h = new pq();
    private final int i;

    jy(int var3) {
        this.i = var3;
    }

    public static jy a(int var0) {
        return (jy)h.a(var0);
    }

    static {
        for (jy var3 : values()) {
            h.a(var3.i, var3);
        }
    }
}

