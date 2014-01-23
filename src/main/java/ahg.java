public class ahg {
    public final int a;
    public final int b;

    public ahg(int var1, int var2) {
        this.a = var1;
        this.b = var2;
    }

    public static long a(int var0, int var1) {
        return var0 & 4294967295L | (var1 & 4294967295L) << 32;
    }

    @Override
    public int hashCode() {
        int var1 = 1664525 * this.a + 1013904223;
        int var2 = 1664525 * (this.b ^ -559038737) + 1013904223;
        return var1 ^ var2;
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (!(var1 instanceof ahg)) {
            return false;
        }

        ahg var2 = (ahg)var1;
        return this.a == var2.a && this.b == var2.b;
    }

    public int a() {
        return (this.a << 4) + 8;
    }

    public int b() {
        return (this.b << 4) + 8;
    }

    public cw a(int var1) {
        return new cw(this.a(), var1, this.b());
    }

    @Override
    public String toString() {
        return "[" + this.a + ", " + this.b + "]";
    }
}

