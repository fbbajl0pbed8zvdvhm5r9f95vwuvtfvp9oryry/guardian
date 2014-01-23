import com.mojang.authlib.GameProfile;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class boz extends bov {
    private boolean b;
    private int c;
    private double d;
    private double e;
    private double f;
    private double g;
    private double h;

    public boz(ahn var1, GameProfile var2) {
        super(var1, var2);
        this.L = 0.0F;
        this.W = 0.0F;
        this.X = true;
        this.cc = 0.25F;
        this.j = 10.0;
    }

    @Override
    protected void d_() {
        this.L = 0.0F;
    }

    @Override
    public boolean a(ri var1, float var2) {
        return true;
    }

    @Override
    public void a(double var1, double var3, double var5, float var7, float var8, int var9) {
        this.d = var1;
        this.e = var3;
        this.f = var5;
        this.g = var7;
        this.h = var8;
        this.c = var9;
    }

    @Override
    public void m_() {
        this.cc = 0.0F;
        super.m_();
        this.aE = this.aF;
        double var1 = this.s - this.p;
        double var3 = this.u - this.r;
        float var5 = py.a(var1 * var1 + var3 * var3) * 4.0F;
        if (var5 > 1.0F) {
            var5 = 1.0F;
        }

        this.aF = this.aF + (var5 - this.aF) * 0.4F;
        this.aG = this.aG + this.aF;
        if (!this.b && this.ar() && this.bm.a[this.bm.c] != null) {
            ado var6 = this.bm.a[this.bm.c];
            this.a(this.bm.a[this.bm.c], var6.b().d_(var6));
            this.b = true;
        } else if (this.b && !this.ar()) {
            this.bC();
            this.b = false;
        }
    }

    @Override
    public float Z() {
        return 0.0F;
    }

    @Override
    public void e() {
        super.bt();
        if (this.c > 0) {
            double var1 = this.s + (this.d - this.s) / this.c;
            double var3 = this.t + (this.e - this.t) / this.c;
            double var5 = this.u + (this.f - this.u) / this.c;
            double var7 = this.g - this.y;

            while (var7 < -180.0) {
                var7 += 360.0;
            }

            while (var7 >= 180.0) {
                var7 -= 360.0;
            }

            this.y = (float)(this.y + var7 / this.c);
            this.z = (float)(this.z + (this.h - this.z) / this.c);
            this.c--;
            this.b(var1, var3, var5);
            this.b(this.y, this.z);
        }

        this.br = this.bs;
        float var9 = py.a(this.v * this.v + this.x * this.x);
        float var2 = (float)Math.atan(-this.w * 0.2F) * 15.0F;
        if (var9 > 0.1F) {
            var9 = 0.1F;
        }

        if (!this.D || this.aU() <= 0.0F) {
            var9 = 0.0F;
        }

        if (this.D || this.aU() <= 0.0F) {
            var2 = 0.0F;
        }

        this.bs = this.bs + (var9 - this.bs) * 0.4F;
        this.aJ = this.aJ + (var2 - this.aJ) * 0.8F;
    }

    @Override
    public void c(int var1, ado var2) {
        if (var1 == 0) {
            this.bm.a[this.bm.c] = var2;
        } else {
            this.bm.b[var1 - 1] = var2;
        }
    }

    @Override
    public float h() {
        return 1.82F;
    }

    @Override
    public void a(fv var1) {
        bby.B().r.b().a(var1);
    }

    @Override
    public boolean a(int var1, String var2) {
        return false;
    }

    @Override
    public cw e_() {
        return new cw(this.s + 0.5, this.t + 0.5, this.u + 0.5);
    }
}

