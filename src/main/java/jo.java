public enum jo {
    a(0),
    b(1);

    private static final jo[] c = new jo[values().length];
    private final int d;

    jo(int var3) {
        this.d = var3;
    }

    static {
        for (jo var3 : values()) {
            c[var3.d] = var3;
        }
    }
}

