public enum jg {
    a(0),
    b(1),
    c(2);

    private final int d;
    private static final jg[] e = new jg[values().length];

    jg(int var3) {
        this.d = var3;
    }

    static {
        for (jg var3 : values()) {
            e[var3.d] = var3;
        }
    }
}

