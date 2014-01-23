import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class arr {
    public static final float[] a = new float[]{1.0F, 0.75F, 0.5F, 0.25F, 0.0F, 0.25F, 0.5F, 0.75F};
    protected ahn b;
    private ahx h;
    private String i;
    protected aim c;
    protected boolean d;
    protected boolean e;
    protected final float[] f = new float[16];
    protected int g;
    private final float[] j = new float[4];

    public final void a(ahn var1) {
        this.b = var1;
        this.h = var1.O().u();
        this.i = var1.O().A();
        this.b();
        this.a();
    }

    protected void a() {
        float var1 = 0.0F;

        for (int var2 = 0; var2 <= 15; var2++) {
            float var3 = 1.0F - var2 / 15.0F;
            this.f[var2] = (1.0F - var3) / (var3 * 3.0F + 1.0F) * (1.0F - var1) + var1;
        }
    }

    protected void b() {
        if (this.b.O().u() == ahx.c) {
            atv var1 = atv.a(this.b.O().A());
            this.c = new aip(aif.a(var1.a(), aif.ac), 0.5F);
        } else {
            this.c = new aim(this.b);
        }
    }

    public aqw c() {
        return this.h == ahx.c ? new arx(this.b, this.b.I(), this.b.O().s(), this.i) : new asc(this.b, this.b.I(), this.b.O().s());
    }

    public boolean a(int var1, int var2) {
        return this.b.b(new cw(var1, 0, var2)) == ajz.c;
    }

    public float a(long var1, float var3) {
        int var4 = (int)(var1 % 24000L);
        float var5 = (var4 + var3) / 24000.0F - 0.25F;
        if (var5 < 0.0F) {
            var5++;
        }

        if (var5 > 1.0F) {
            var5--;
        }

        float var6 = var5;
        var5 = 1.0F - (float)((Math.cos(var5 * Math.PI) + 1.0) / 2.0);
        return var6 + (var5 - var6) / 3.0F;
    }

    public int a(long var1) {
        return (int)(var1 / 24000L % 8L + 8L) % 8;
    }

    public boolean d() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public float[] a(float var1, float var2) {
        float var3 = 0.4F;
        float var4 = py.b(var1 * (float) Math.PI * 2.0F) - 0.0F;
        float var5 = -0.0F;
        if (var4 >= var5 - var3 && var4 <= var5 + var3) {
            float var6 = (var4 - var5) / var3 * 0.5F + 0.5F;
            float var7 = 1.0F - (1.0F - py.a(var6 * (float) Math.PI)) * 0.99F;
            var7 *= var7;
            this.j[0] = var6 * 0.3F + 0.7F;
            this.j[1] = var6 * var6 * 0.7F + 0.2F;
            this.j[2] = var6 * var6 * 0.0F + 0.2F;
            this.j[3] = var7;
            return this.j;
        } else {
            return null;
        }
    }

    @Environment(EnvType.CLIENT)
    public bbg b(float var1, float var2) {
        float var3 = py.b(var1 * (float) Math.PI * 2.0F) * 2.0F + 0.5F;
        if (var3 < 0.0F) {
            var3 = 0.0F;
        }

        if (var3 > 1.0F) {
            var3 = 1.0F;
        }

        float var4 = 0.7529412F;
        float var5 = 0.84705883F;
        float var6 = 1.0F;
        var4 *= var3 * 0.94F + 0.06F;
        var5 *= var3 * 0.94F + 0.06F;
        var6 *= var3 * 0.91F + 0.09F;
        return new bbg(var4, var5, var6);
    }

    public boolean e() {
        return true;
    }

    public static arr a(int var0) {
        if (var0 == -1) {
            return new ars();
        } else if (var0 == 0) {
            return new art();
        } else {
            return var0 == 1 ? new aru() : null;
        }
    }

    @Environment(EnvType.CLIENT)
    public float f() {
        return 128.0F;
    }

    @Environment(EnvType.CLIENT)
    public boolean g() {
        return true;
    }

    public cw h() {
        return null;
    }

    public int i() {
        return this.h == ahx.c ? 4 : 64;
    }

    @Environment(EnvType.CLIENT)
    public boolean j() {
        return this.h != ahx.c && !this.e;
    }

    @Environment(EnvType.CLIENT)
    public double k() {
        return this.h == ahx.c ? 1.0 : 0.03125;
    }

    @Environment(EnvType.CLIENT)
    public boolean b(int var1, int var2) {
        return false;
    }

    public abstract String l();

    public abstract String m();

    public aim n() {
        return this.c;
    }

    public boolean o() {
        return this.d;
    }

    public boolean p() {
        return this.e;
    }

    public float[] q() {
        return this.f;
    }

    public int r() {
        return this.g;
    }
}

