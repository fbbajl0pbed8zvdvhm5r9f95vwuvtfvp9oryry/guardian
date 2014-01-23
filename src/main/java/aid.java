public class aid implements Comparable {
    private static long d;
    private final aju e;
    public final cw a;
    public long b;
    public int c;
    private long f;

    public aid(cw var1, aju var2) {
        this.f = d++;
        this.a = var1;
        this.e = var2;
    }

    @Override
    public boolean equals(Object var1) {
        if (!(var1 instanceof aid)) {
            return false;
        }

        aid var2 = (aid)var1;
        return this.a.equals(var2.a) && aju.a(this.e, var2.e);
    }

    @Override
    public int hashCode() {
        return this.a.hashCode();
    }

    public aid a(long var1) {
        this.b = var1;
        return this;
    }

    public void a(int var1) {
        this.c = var1;
    }

    public int a(aid var1) {
        if (this.b < var1.b) {
            return -1;
        } else if (this.b > var1.b) {
            return 1;
        } else if (this.c != var1.c) {
            return this.c - var1.c;
        } else if (this.f < var1.f) {
            return -1;
        } else {
            return this.f > var1.f ? 1 : 0;
        }
    }

    @Override
    public String toString() {
        return aju.b(this.e) + ": " + this.a + ", " + this.b + ", " + this.c + ", " + this.f;
    }

    public aju a() {
        return this.e;
    }
}

