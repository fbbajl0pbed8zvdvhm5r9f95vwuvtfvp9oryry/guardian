public enum dh {
    a(1, "Towards positive"),
    b(-1, "Towards negative");

    private final int c;
    private final String d;

    dh(int var3, String var4) {
        this.c = var3;
        this.d = var4;
    }

    public int a() {
        return this.c;
    }

    @Override
    public String toString() {
        return this.d;
    }
}

