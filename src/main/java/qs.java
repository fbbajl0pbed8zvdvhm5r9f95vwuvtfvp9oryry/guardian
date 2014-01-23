public enum qs {
    a(0, "options.difficulty.peaceful"),
    b(1, "options.difficulty.easy"),
    c(2, "options.difficulty.normal"),
    d(3, "options.difficulty.hard");

    private static final qs[] e = new qs[values().length];
    private final int f;
    private final String g;

    qs(int var3, String var4) {
        this.f = var3;
        this.g = var4;
    }

    public int a() {
        return this.f;
    }

    public static qs a(int var0) {
        return e[var0 % e.length];
    }

    public String b() {
        return this.g;
    }

    static {
        for (qs var3 : values()) {
            e[var3.f] = var3;
        }
    }
}

