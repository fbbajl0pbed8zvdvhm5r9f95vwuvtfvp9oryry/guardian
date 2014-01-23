import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class xx extends ru {
    public int a;
    private sr b;

    public xx(ahn var1) {
        super(var1);
        this.k = true;
        this.a(0.98F, 0.98F);
        this.L = this.N / 2.0F;
    }

    public xx(ahn var1, double var2, double var4, double var6, sr var8) {
        this(var1);
        this.b(var2, var4, var6);
        float var9 = (float)(Math.random() * (float) Math.PI * 2.0);
        this.v = -((float)Math.sin(var9)) * 0.02F;
        this.w = 0.2F;
        this.x = -((float)Math.cos(var9)) * 0.02F;
        this.a = 80;
        this.p = var2;
        this.q = var4;
        this.r = var6;
        this.b = var8;
    }

    @Override
    protected void c() {
    }

    @Override
    protected boolean f_() {
        return false;
    }

    @Override
    public boolean U() {
        return !this.K;
    }

    @Override
    public void m_() {
        this.p = this.s;
        this.q = this.t;
        this.r = this.u;
        this.w -= 0.04F;
        this.d(this.v, this.w, this.x);
        this.v *= 0.98F;
        this.w *= 0.98F;
        this.x *= 0.98F;
        if (this.D) {
            this.v *= 0.7F;
            this.x *= 0.7F;
            this.w *= -0.5;
        }

        if (this.a-- <= 0) {
            this.E();
            if (!this.o.C) {
                this.f();
            }
        } else {
            this.o.a("smoke", this.s, this.t + 0.5, this.u, 0.0, 0.0, 0.0);
        }
    }

    private void f() {
        float var1 = 4.0F;
        this.o.a(this, this.s, this.t, this.u, var1, true);
    }

    @Override
    protected void b(ea var1) {
        var1.a("Fuse", (byte)this.a);
    }

    @Override
    protected void a(ea var1) {
        this.a = var1.d("Fuse");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float Z() {
        return 0.0F;
    }

    public sr e() {
        return this.b;
    }
}

