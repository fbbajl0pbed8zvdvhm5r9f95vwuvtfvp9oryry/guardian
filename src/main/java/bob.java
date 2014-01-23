import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bob extends ru {
    protected int b;
    protected int c;
    protected float d;
    protected float e;
    protected int f;
    protected int g;
    protected float h;
    protected float i;
    protected float at;
    protected float au;
    protected float av;
    protected float aw = 1.0F;
    protected qu ax;
    public static double ay;
    public static double az;
    public static double aA;

    protected bob(ahn var1, double var2, double var4, double var6) {
        super(var1);
        this.a(0.2F, 0.2F);
        this.L = this.N / 2.0F;
        this.b(var2, var4, var6);
        this.S = var2;
        this.T = var4;
        this.U = var6;
        this.at = this.au = this.av = 1.0F;
        this.d = this.Z.nextFloat() * 3.0F;
        this.e = this.Z.nextFloat() * 3.0F;
        this.h = (this.Z.nextFloat() * 0.5F + 0.5F) * 2.0F;
        this.g = (int)(4.0F / (this.Z.nextFloat() * 0.9F + 0.1F));
        this.f = 0;
    }

    public bob(ahn var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        this(var1, var2, var4, var6);
        this.v = var8 + (Math.random() * 2.0 - 1.0) * 0.4F;
        this.w = var10 + (Math.random() * 2.0 - 1.0) * 0.4F;
        this.x = var12 + (Math.random() * 2.0 - 1.0) * 0.4F;
        float var14 = (float)(Math.random() + Math.random() + 1.0) * 0.15F;
        float var15 = py.a(this.v * this.v + this.w * this.w + this.x * this.x);
        this.v = this.v / var15 * var14 * 0.4F;
        this.w = this.w / var15 * var14 * 0.4F + 0.1F;
        this.x = this.x / var15 * var14 * 0.4F;
    }

    public bob a(float var1) {
        this.v *= var1;
        this.w = (this.w - 0.1F) * var1 + 0.1F;
        this.x *= var1;
        return this;
    }

    public bob e(float var1) {
        this.a(0.2F * var1, 0.2F * var1);
        this.h *= var1;
        return this;
    }

    public void b(float var1, float var2, float var3) {
        this.at = var1;
        this.au = var2;
        this.av = var3;
    }

    public void f(float var1) {
        this.aw = var1;
    }

    public float b() {
        return this.at;
    }

    public float d() {
        return this.au;
    }

    public float e() {
        return this.av;
    }

    @Override
    protected boolean f_() {
        return false;
    }

    @Override
    protected void c() {
    }

    @Override
    public void m_() {
        this.p = this.s;
        this.q = this.t;
        this.r = this.u;
        if (this.f++ >= this.g) {
            this.E();
        }

        this.w = this.w - 0.04 * this.i;
        this.d(this.v, this.w, this.x);
        this.v *= 0.98F;
        this.w *= 0.98F;
        this.x *= 0.98F;
        if (this.D) {
            this.v *= 0.7F;
            this.x *= 0.7F;
        }
    }

    public void a(bpw var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        float var8 = this.b / 16.0F;
        float var9 = var8 + 0.0624375F;
        float var10 = this.c / 16.0F;
        float var11 = var10 + 0.0624375F;
        float var12 = 0.1F * this.h;
        if (this.ax != null) {
            var8 = this.ax.c();
            var9 = this.ax.d();
            var10 = this.ax.e();
            var11 = this.ax.f();
        }

        float var13 = (float)(this.p + (this.s - this.p) * var2 - ay);
        float var14 = (float)(this.q + (this.t - this.q) * var2 - az);
        float var15 = (float)(this.r + (this.u - this.r) * var2 - aA);
        var1.a(this.at, this.au, this.av, this.aw);
        var1.a(var13 - var3 * var12 - var6 * var12, var14 - var4 * var12, var15 - var5 * var12 - var7 * var12, var9, var11);
        var1.a(var13 - var3 * var12 + var6 * var12, var14 + var4 * var12, var15 - var5 * var12 + var7 * var12, var9, var10);
        var1.a(var13 + var3 * var12 + var6 * var12, var14 + var4 * var12, var15 + var5 * var12 + var7 * var12, var8, var10);
        var1.a(var13 + var3 * var12 - var6 * var12, var14 - var4 * var12, var15 + var5 * var12 - var7 * var12, var8, var11);
    }

    public int a() {
        return 0;
    }

    @Override
    public void b(ea var1) {
    }

    @Override
    public void a(ea var1) {
    }

    public void a(qu var1) {
        if (this.a() == 1) {
            this.ax = var1;
        } else {
            if (this.a() != 2) {
                throw new RuntimeException("Invalid call to Particle.setTex, use coordinate methods");
            }

            this.ax = var1;
        }
    }

    public void k(int var1) {
        if (this.a() != 0) {
            throw new RuntimeException("Invalid call to Particle.setMiscTex");
        }

        this.b = var1 % 16;
        this.c = var1 / 16;
    }

    public void g() {
        this.b++;
    }

    @Override
    public boolean aw() {
        return false;
    }

    @Override
    public String toString() {
        return this.getClass().getSimpleName()
            + ", Pos ("
            + this.s
            + ","
            + this.t
            + ","
            + this.u
            + "), RGBA ("
            + this.at
            + ","
            + this.au
            + ","
            + this.av
            + ","
            + this.aw
            + "), Age "
            + this.f;
    }
}

