import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class bdw {
    private final bby k;
    protected int a;
    private int l;
    protected int b;
    protected int c;
    protected int d;
    protected int e;
    protected final int f;
    private int m;
    private int n;
    protected int g;
    protected int h;
    protected boolean i = true;
    private float o = -2.0F;
    private float p;
    private float q;
    private int r = -1;
    private long s;
    private boolean t = true;
    private boolean u;
    protected int j;
    private boolean v = true;

    public bdw(bby var1, int var2, int var3, int var4, int var5, int var6) {
        this.k = var1;
        this.a = var2;
        this.l = var3;
        this.b = var4;
        this.c = var5;
        this.f = var6;
        this.e = 0;
        this.d = var2;
    }

    public void a(int var1, int var2, int var3, int var4) {
        this.a = var1;
        this.l = var2;
        this.b = var3;
        this.c = var4;
        this.e = 0;
        this.d = var1;
    }

    public void a(boolean var1) {
        this.t = var1;
    }

    protected void a(boolean var1, int var2) {
        this.u = var1;
        this.j = var2;
        if (!var1) {
            this.j = 0;
        }
    }

    protected abstract int b();

    protected abstract void a(int i, boolean bl, int j, int k);

    protected abstract boolean a(int i);

    protected int e() {
        return this.b() * this.f + this.j;
    }

    protected abstract void a();

    protected abstract void a(int i, int j, int k, int l, bpw var5, int m, int n);

    protected void a(int var1, int var2, bpw var3) {
    }

    protected void a(int var1, int var2) {
    }

    protected void b(int var1, int var2) {
    }

    public int c(int var1, int var2) {
        int var3 = this.e + this.a / 2 - this.c() / 2;
        int var4 = this.e + this.a / 2 + this.c() / 2;
        int var5 = var2 - this.b - this.j + (int)this.q - 4;
        int var6 = var5 / this.f;
        return var1 < this.d() && var1 >= var3 && var1 <= var4 && var6 >= 0 && var5 >= 0 && var6 < this.b() ? var6 : -1;
    }

    public void d(int var1, int var2) {
        this.m = var1;
        this.n = var2;
    }

    private void k() {
        int var1 = this.f();
        if (var1 < 0) {
            var1 /= 2;
        }

        if (!this.i && var1 < 0) {
            var1 = 0;
        }

        if (this.q < 0.0F) {
            this.q = 0.0F;
        }

        if (this.q > var1) {
            this.q = var1;
        }
    }

    public int f() {
        return this.e() - (this.c - this.b - 4);
    }

    public int g() {
        return (int)this.q;
    }

    public boolean e(int var1) {
        return var1 >= this.b && var1 <= this.c;
    }

    public void f(int var1) {
        this.q += var1;
        this.k();
        this.o = -2.0F;
    }

    public void a(bdj var1) {
        if (var1.l) {
            if (var1.k == this.m) {
                this.q = this.q - this.f * 2 / 3;
                this.o = -2.0F;
                this.k();
            } else if (var1.k == this.n) {
                this.q = this.q + this.f * 2 / 3;
                this.o = -2.0F;
                this.k();
            }
        }
    }

    public void a(int var1, int var2, float var3) {
        this.g = var1;
        this.h = var2;
        this.a();
        int var4 = this.b();
        int var5 = this.d();
        int var6 = var5 + 6;
        if (var1 > this.e && var1 < this.d && var2 > this.b && var2 < this.c) {
            if (!Mouse.isButtonDown(0) || !this.i()) {
                for (; !this.k.u.y && Mouse.next(); this.k.n.d()) {
                    int var15 = Mouse.getEventDWheel();
                    if (var15 != 0) {
                        if (var15 > 0) {
                            var15 = -1;
                        } else if (var15 < 0) {
                            var15 = 1;
                        }

                        this.q = this.q + var15 * this.f / 2;
                    }
                }

                this.o = -1.0F;
            } else if (this.o == -1.0F) {
                boolean var7 = true;
                if (var2 >= this.b && var2 <= this.c) {
                    int var8 = this.a / 2 - this.c() / 2;
                    int var9 = this.a / 2 + this.c() / 2;
                    int var10 = var2 - this.b - this.j + (int)this.q - 4;
                    int var11 = var10 / this.f;
                    if (var1 >= var8 && var1 <= var9 && var11 >= 0 && var10 >= 0 && var11 < var4) {
                        boolean var12 = var11 == this.r && bby.K() - this.s < 250L;
                        this.a(var11, var12, var1, var2);
                        this.r = var11;
                        this.s = bby.K();
                    } else if (var1 >= var8 && var1 <= var9 && var10 < 0) {
                        this.a(var1 - var8, var2 - this.b + (int)this.q - 4);
                        var7 = false;
                    }

                    if (var1 >= var5 && var1 <= var6) {
                        this.p = -1.0F;
                        int var21 = this.f();
                        if (var21 < 1) {
                            var21 = 1;
                        }

                        int var13 = (int)((float)((this.c - this.b) * (this.c - this.b)) / this.e());
                        if (var13 < 32) {
                            var13 = 32;
                        }

                        if (var13 > this.c - this.b - 8) {
                            var13 = this.c - this.b - 8;
                        }

                        this.p = this.p / ((float)(this.c - this.b - var13) / var21);
                    } else {
                        this.p = 1.0F;
                    }

                    if (var7) {
                        this.o = var2;
                    } else {
                        this.o = -2.0F;
                    }
                } else {
                    this.o = -2.0F;
                }
            } else if (this.o >= 0.0F) {
                this.q = this.q - (var2 - this.o) * this.p;
                this.o = var2;
            }
        }

        this.k();
        GL11.glDisable(2896);
        GL11.glDisable(2912);
        bpw var16 = bpw.a;
        this.k.P().a(bde.b);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var17 = 32.0F;
        var16.b();
        var16.c(2105376);
        var16.a(this.e, this.c, 0.0, this.e / var17, (this.c + (int)this.q) / var17);
        var16.a(this.d, this.c, 0.0, this.d / var17, (this.c + (int)this.q) / var17);
        var16.a(this.d, this.b, 0.0, this.d / var17, (this.b + (int)this.q) / var17);
        var16.a(this.e, this.b, 0.0, this.e / var17, (this.b + (int)this.q) / var17);
        var16.a();
        int var18 = this.e + this.a / 2 - this.c() / 2 + 2;
        int var19 = this.b + 4 - (int)this.q;
        if (this.u) {
            this.a(var18, var19, var16);
        }

        this.b(var18, var19, var1, var2);
        GL11.glDisable(2929);
        byte var20 = 4;
        this.c(0, this.b, 255, 255);
        this.c(this.c, this.l, 255, 255);
        GL11.glEnable(3042);
        cbj.c(770, 771, 0, 1);
        GL11.glDisable(3008);
        GL11.glShadeModel(7425);
        GL11.glDisable(3553);
        var16.b();
        var16.a(0, 0);
        var16.a(this.e, this.b + var20, 0.0, 0.0, 1.0);
        var16.a(this.d, this.b + var20, 0.0, 1.0, 1.0);
        var16.a(0, 255);
        var16.a(this.d, this.b, 0.0, 1.0, 0.0);
        var16.a(this.e, this.b, 0.0, 0.0, 0.0);
        var16.a();
        var16.b();
        var16.a(0, 255);
        var16.a(this.e, this.c, 0.0, 0.0, 1.0);
        var16.a(this.d, this.c, 0.0, 1.0, 1.0);
        var16.a(0, 0);
        var16.a(this.d, this.c - var20, 0.0, 1.0, 0.0);
        var16.a(this.e, this.c - var20, 0.0, 0.0, 0.0);
        var16.a();
        int var22 = this.f();
        if (var22 > 0) {
            int var23 = (this.c - this.b) * (this.c - this.b) / this.e();
            if (var23 < 32) {
                var23 = 32;
            }

            if (var23 > this.c - this.b - 8) {
                var23 = this.c - this.b - 8;
            }

            int var14 = (int)this.q * (this.c - this.b - var23) / var22 + this.b;
            if (var14 < this.b) {
                var14 = this.b;
            }

            var16.b();
            var16.a(0, 255);
            var16.a(var5, this.c, 0.0, 0.0, 1.0);
            var16.a(var6, this.c, 0.0, 1.0, 1.0);
            var16.a(var6, this.b, 0.0, 1.0, 0.0);
            var16.a(var5, this.b, 0.0, 0.0, 0.0);
            var16.a();
            var16.b();
            var16.a(8421504, 255);
            var16.a(var5, var14 + var23, 0.0, 0.0, 1.0);
            var16.a(var6, var14 + var23, 0.0, 1.0, 1.0);
            var16.a(var6, var14, 0.0, 1.0, 0.0);
            var16.a(var5, var14, 0.0, 0.0, 0.0);
            var16.a();
            var16.b();
            var16.a(12632256, 255);
            var16.a(var5, var14 + var23 - 1, 0.0, 0.0, 1.0);
            var16.a(var6 - 1, var14 + var23 - 1, 0.0, 1.0, 1.0);
            var16.a(var6 - 1, var14, 0.0, 1.0, 0.0);
            var16.a(var5, var14, 0.0, 0.0, 0.0);
            var16.a();
        }

        this.b(var1, var2);
        GL11.glEnable(3553);
        GL11.glShadeModel(7424);
        GL11.glEnable(3008);
        GL11.glDisable(3042);
    }

    public void b(boolean var1) {
        this.v = var1;
    }

    public boolean i() {
        return this.v;
    }

    public int c() {
        return 220;
    }

    protected void b(int var1, int var2, int var3, int var4) {
        int var5 = this.b();
        bpw var6 = bpw.a;

        for (int var7 = 0; var7 < var5; var7++) {
            int var8 = var2 + var7 * this.f + this.j;
            int var9 = this.f - 4;
            if (var8 <= this.c && var8 + var9 >= this.b) {
                if (this.t && this.a(var7)) {
                    int var10 = this.e + (this.a / 2 - this.c() / 2);
                    int var11 = this.e + this.a / 2 + this.c() / 2;
                    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                    GL11.glDisable(3553);
                    var6.b();
                    var6.c(8421504);
                    var6.a(var10, var8 + var9 + 2, 0.0, 0.0, 1.0);
                    var6.a(var11, var8 + var9 + 2, 0.0, 1.0, 1.0);
                    var6.a(var11, var8 - 2, 0.0, 1.0, 0.0);
                    var6.a(var10, var8 - 2, 0.0, 0.0, 0.0);
                    var6.c(0);
                    var6.a(var10 + 1, var8 + var9 + 1, 0.0, 0.0, 1.0);
                    var6.a(var11 - 1, var8 + var9 + 1, 0.0, 1.0, 1.0);
                    var6.a(var11 - 1, var8 - 1, 0.0, 1.0, 0.0);
                    var6.a(var10 + 1, var8 - 1, 0.0, 0.0, 0.0);
                    var6.a();
                    GL11.glEnable(3553);
                }

                this.a(var7, var1, var8, var9, var6, var3, var4);
            }
        }
    }

    protected int d() {
        return this.a / 2 + 124;
    }

    private void c(int var1, int var2, int var3, int var4) {
        bpw var5 = bpw.a;
        this.k.P().a(bde.b);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var6 = 32.0F;
        var5.b();
        var5.a(4210752, var4);
        var5.a(this.e, var2, 0.0, 0.0, var2 / var6);
        var5.a(this.e + this.a, var2, 0.0, this.a / var6, var2 / var6);
        var5.a(4210752, var3);
        var5.a(this.e + this.a, var1, 0.0, this.a / var6, var1 / var6);
        var5.a(this.e, var1, 0.0, 0.0, var1 / var6);
        var5.a();
    }

    public void g(int var1) {
        this.e = var1;
        this.d = var1 + this.a;
    }

    public int j() {
        return this.f;
    }
}

