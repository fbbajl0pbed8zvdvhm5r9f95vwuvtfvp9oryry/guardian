public enum adn {
    a(0, 59, 2.0F, 0.0F, 15),
    b(1, 131, 4.0F, 1.0F, 5),
    c(2, 250, 6.0F, 2.0F, 14),
    d(3, 1561, 8.0F, 3.0F, 10),
    e(0, 32, 12.0F, 0.0F, 22);

    private final int f;
    private final int g;
    private final float h;
    private final float i;
    private final int j;

    adn(int var3, int var4, float var5, float var6, int var7) {
        this.f = var3;
        this.g = var4;
        this.h = var5;
        this.i = var6;
        this.j = var7;
    }

    public int a() {
        return this.g;
    }

    public float b() {
        return this.h;
    }

    public float c() {
        return this.i;
    }

    public int d() {
        return this.f;
    }

    public int e() {
        return this.j;
    }

    public adm f() {
        if (this == a) {
            return adm.a(ajz.f);
        } else if (this == b) {
            return adm.a(ajz.e);
        } else if (this == e) {
            return adp.k;
        } else if (this == c) {
            return adp.j;
        } else {
            return this == d ? adp.i : null;
        }
    }
}

