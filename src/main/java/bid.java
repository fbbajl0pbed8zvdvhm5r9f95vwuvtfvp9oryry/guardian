import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class bid {
    private final bby a;
    private int g;
    private int h;
    protected int b;
    protected int c;
    private int i;
    private int j;
    protected final int d;
    private int k;
    private int l;
    protected int e;
    protected int f;
    private float m = -2.0F;
    private float n;
    private float o;
    private int p = -1;
    private long q;
    private boolean r = true;
    private boolean s;
    private int t;

    public bid(bby var1, int var2, int var3, int var4, int var5, int var6) {
        this.a = var1;
        this.g = var2;
        this.h = var3;
        this.b = var4;
        this.c = var5;
        this.d = var6;
        this.j = 0;
        this.i = var2;
    }

    public void a(int var1, int var2, int var3, int var4) {
        this.g = var1;
        this.h = var2;
        this.b = var3;
        this.c = var4;
        this.j = 0;
        this.i = var1;
    }

    protected abstract int a();

    protected abstract void a(int i, boolean bl);

    protected abstract boolean a(int i);

    protected abstract boolean b(int i);

    protected int b() {
        return this.a() * this.d + this.t;
    }

    protected abstract void c();

    protected abstract void a(int i, int j, int k, int l, bpw var5);

    protected void a(int var1, int var2, bpw var3) {
    }

    protected void a(int var1, int var2) {
    }

    protected void b(int var1, int var2) {
    }

    private void h() {
        int var1 = this.d();
        if (var1 < 0) {
            var1 /= 2;
        }

        if (this.o < 0.0F) {
            this.o = 0.0F;
        }

        if (this.o > var1) {
            this.o = var1;
        }
    }

    public int d() {
        return this.b() - (this.c - this.b - 4);
    }

    public void a(bdj var1) {
        if (var1.l) {
            if (var1.k == this.k) {
                this.o = this.o - this.d * 2 / 3;
                this.m = -2.0F;
                this.h();
            } else if (var1.k == this.l) {
                this.o = this.o + this.d * 2 / 3;
                this.m = -2.0F;
                this.h();
            }
        }
    }

    public void a(int var1, int var2, float var3) {
        this.e = var1;
        this.f = var2;
        this.c();
        int var4 = this.a();
        int var5 = this.g();
        int var6 = var5 + 6;
        if (Mouse.isButtonDown(0)) {
            if (this.m == -1.0F) {
                boolean var16 = true;
                if (var2 >= this.b && var2 <= this.c) {
                    int var8 = this.g / 2 - 110;
                    int var9 = this.g / 2 + 110;
                    int var10 = var2 - this.b - this.t + (int)this.o - 4;
                    int var11 = var10 / this.d;
                    if (var1 >= var8 && var1 <= var9 && var11 >= 0 && var10 >= 0 && var11 < var4) {
                        boolean var12 = var11 == this.p && bby.K() - this.q < 250L;
                        this.a(var11, var12);
                        this.p = var11;
                        this.q = bby.K();
                    } else if (var1 >= var8 && var1 <= var9 && var10 < 0) {
                        this.a(var1 - var8, var2 - this.b + (int)this.o - 4);
                        var16 = false;
                    }

                    if (var1 >= var5 && var1 <= var6) {
                        this.n = -1.0F;
                        int var23 = this.d();
                        if (var23 < 1) {
                            var23 = 1;
                        }

                        int var13 = (int)((float)((this.c - this.b) * (this.c - this.b)) / this.b());
                        if (var13 < 32) {
                            var13 = 32;
                        }

                        if (var13 > this.c - this.b - 8) {
                            var13 = this.c - this.b - 8;
                        }

                        this.n = this.n / ((float)(this.c - this.b - var13) / var23);
                    } else {
                        this.n = 1.0F;
                    }

                    if (var16) {
                        this.m = var2;
                    } else {
                        this.m = -2.0F;
                    }
                } else {
                    this.m = -2.0F;
                }
            } else if (this.m >= 0.0F) {
                this.o = this.o - (var2 - this.m) * this.n;
                this.m = var2;
            }
        } else {
            while (!this.a.u.y && Mouse.next()) {
                int var7 = Mouse.getEventDWheel();
                if (var7 != 0) {
                    if (var7 > 0) {
                        var7 = -1;
                    } else if (var7 < 0) {
                        var7 = 1;
                    }

                    this.o = this.o + var7 * this.d / 2;
                }
            }

            this.m = -1.0F;
        }

        this.h();
        GL11.glDisable(2896);
        GL11.glDisable(2912);
        bpw var17 = bpw.a;
        this.a.P().a(bde.b);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var18 = 32.0F;
        var17.b();
        var17.c(2105376);
        var17.a(this.j, this.c, 0.0, this.j / var18, (this.c + (int)this.o) / var18);
        var17.a(this.i, this.c, 0.0, this.i / var18, (this.c + (int)this.o) / var18);
        var17.a(this.i, this.b, 0.0, this.i / var18, (this.b + (int)this.o) / var18);
        var17.a(this.j, this.b, 0.0, this.j / var18, (this.b + (int)this.o) / var18);
        var17.a();
        int var19 = this.g / 2 - 92 - 16;
        int var20 = this.b + 4 - (int)this.o;
        if (this.s) {
            this.a(var19, var20, var17);
        }

        for (int var21 = 0; var21 < var4; var21++) {
            int var24 = var20 + var21 * this.d + this.t;
            int var26 = this.d - 4;
            if (var24 <= this.c && var24 + var26 >= this.b) {
                if (this.r && this.b(var21)) {
                    int var14 = this.g / 2 - 110;
                    int var15 = this.g / 2 + 110;
                    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                    GL11.glDisable(3553);
                    var17.b();
                    var17.c(0);
                    var17.a(var14, var24 + var26 + 2, 0.0, 0.0, 1.0);
                    var17.a(var15, var24 + var26 + 2, 0.0, 1.0, 1.0);
                    var17.a(var15, var24 - 2, 0.0, 1.0, 0.0);
                    var17.a(var14, var24 - 2, 0.0, 0.0, 0.0);
                    var17.a();
                    GL11.glEnable(3553);
                }

                if (this.r && this.a(var21)) {
                    int var28 = this.g / 2 - 110;
                    int var30 = this.g / 2 + 110;
                    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                    GL11.glDisable(3553);
                    var17.b();
                    var17.c(8421504);
                    var17.a(var28, var24 + var26 + 2, 0.0, 0.0, 1.0);
                    var17.a(var30, var24 + var26 + 2, 0.0, 1.0, 1.0);
                    var17.a(var30, var24 - 2, 0.0, 1.0, 0.0);
                    var17.a(var28, var24 - 2, 0.0, 0.0, 0.0);
                    var17.c(0);
                    var17.a(var28 + 1, var24 + var26 + 1, 0.0, 0.0, 1.0);
                    var17.a(var30 - 1, var24 + var26 + 1, 0.0, 1.0, 1.0);
                    var17.a(var30 - 1, var24 - 1, 0.0, 1.0, 0.0);
                    var17.a(var28 + 1, var24 - 1, 0.0, 0.0, 0.0);
                    var17.a();
                    GL11.glEnable(3553);
                }

                this.a(var21, var19, var24, var26, var17);
            }
        }

        GL11.glDisable(2929);
        byte var22 = 4;
        this.b(0, this.b, 255, 255);
        this.b(this.c, this.h, 255, 255);
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        GL11.glDisable(3008);
        GL11.glShadeModel(7425);
        GL11.glDisable(3553);
        var17.b();
        var17.a(0, 0);
        var17.a(this.j, this.b + var22, 0.0, 0.0, 1.0);
        var17.a(this.i, this.b + var22, 0.0, 1.0, 1.0);
        var17.a(0, 255);
        var17.a(this.i, this.b, 0.0, 1.0, 0.0);
        var17.a(this.j, this.b, 0.0, 0.0, 0.0);
        var17.a();
        var17.b();
        var17.a(0, 255);
        var17.a(this.j, this.c, 0.0, 0.0, 1.0);
        var17.a(this.i, this.c, 0.0, 1.0, 1.0);
        var17.a(0, 0);
        var17.a(this.i, this.c - var22, 0.0, 1.0, 0.0);
        var17.a(this.j, this.c - var22, 0.0, 0.0, 0.0);
        var17.a();
        int var25 = this.d();
        if (var25 > 0) {
            int var27 = (this.c - this.b) * (this.c - this.b) / this.b();
            if (var27 < 32) {
                var27 = 32;
            }

            if (var27 > this.c - this.b - 8) {
                var27 = this.c - this.b - 8;
            }

            int var29 = (int)this.o * (this.c - this.b - var27) / var25 + this.b;
            if (var29 < this.b) {
                var29 = this.b;
            }

            var17.b();
            var17.a(0, 255);
            var17.a(var5, this.c, 0.0, 0.0, 1.0);
            var17.a(var6, this.c, 0.0, 1.0, 1.0);
            var17.a(var6, this.b, 0.0, 1.0, 0.0);
            var17.a(var5, this.b, 0.0, 0.0, 0.0);
            var17.a();
            var17.b();
            var17.a(8421504, 255);
            var17.a(var5, var29 + var27, 0.0, 0.0, 1.0);
            var17.a(var6, var29 + var27, 0.0, 1.0, 1.0);
            var17.a(var6, var29, 0.0, 1.0, 0.0);
            var17.a(var5, var29, 0.0, 0.0, 0.0);
            var17.a();
            var17.b();
            var17.a(12632256, 255);
            var17.a(var5, var29 + var27 - 1, 0.0, 0.0, 1.0);
            var17.a(var6 - 1, var29 + var27 - 1, 0.0, 1.0, 1.0);
            var17.a(var6 - 1, var29, 0.0, 1.0, 0.0);
            var17.a(var5, var29, 0.0, 0.0, 0.0);
            var17.a();
        }

        this.b(var1, var2);
        GL11.glEnable(3553);
        GL11.glShadeModel(7424);
        GL11.glEnable(3008);
        GL11.glDisable(3042);
    }

    protected int g() {
        return this.g / 2 + 124;
    }

    private void b(int var1, int var2, int var3, int var4) {
        bpw var5 = bpw.a;
        this.a.P().a(bde.b);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var6 = 32.0F;
        var5.b();
        var5.a(4210752, var4);
        var5.a(0.0, var2, 0.0, 0.0, var2 / var6);
        var5.a(this.g, var2, 0.0, this.g / var6, var2 / var6);
        var5.a(4210752, var3);
        var5.a(this.g, var1, 0.0, this.g / var6, var1 / var6);
        var5.a(0.0, var1, 0.0, 0.0, var1 / var6);
        var5.a();
    }
}

