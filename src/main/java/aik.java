public class aik {
    public float[] a;
    public aif[] b;
    public int c;
    public int d;
    public long e;

    public aik(aij var1, int var2, int var3) {
        this.f = var1;
        this.a = new float[256];
        this.b = new aif[256];
        this.c = var2;
        this.d = var3;
        aij.a(var1).a(this.a, var2 << 4, var3 << 4, 16, 16);
        aij.a(var1).a(this.b, var2 << 4, var3 << 4, 16, 16, false);
    }

    public aif a(int var1, int var2) {
        return this.b[var1 & 15 | (var2 & 15) << 4];
    }
}

