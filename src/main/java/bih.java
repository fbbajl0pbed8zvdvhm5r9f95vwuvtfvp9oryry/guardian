import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class bih {
    private final bby a;
    private final int e;
    private final int f;
    private final int g;
    private final int h;
    protected final int b;
    protected int c;
    protected int d;
    private float i = -2.0F;
    private float j;
    private float k;
    private int l = -1;
    private long m;

    public bih(bby var1, int var2, int var3, int var4, int var5, int var6) {
        this.a = var1;
        this.f = var3;
        this.h = var3 + var5;
        this.b = var6;
        this.e = var2;
        this.g = var2 + var4;
    }

    protected abstract int a();

    protected abstract void a(int i, boolean bl);

    protected abstract boolean a(int i);

    protected int b() {
        return this.a() * this.b;
    }

    protected abstract void c();

    protected abstract void a(int i, int j, int k, int l, bpw var5);

    private void f() {
        int var1 = this.d();
        if (var1 < 0) {
            var1 = 0;
        }

        if (this.k < 0.0F) {
            this.k = 0.0F;
        }

        if (this.k > var1) {
            this.k = var1;
        }
    }

    public int d() {
        return this.b() - (this.h - this.f - 4);
    }

    public void a(int var1, int var2, float var3) {
        this.c = var1;
        this.d = var2;
        this.c();
        int var4 = this.a();
        int var5 = this.e();
        int var6 = var5 + 6;
        if (Mouse.isButtonDown(0)) {
            if (this.i == -1.0F) {
                boolean var16 = true;
                if (var2 >= this.f && var2 <= this.h) {
                    int var8 = this.e + 2;
                    int var9 = this.g - 2;
                    int var10 = var2 - this.f + (int)this.k - 4;
                    int var11 = var10 / this.b;
                    if (var1 >= var8 && var1 <= var9 && var11 >= 0 && var10 >= 0 && var11 < var4) {
                        boolean var12 = var11 == this.l && bby.K() - this.m < 250L;
                        this.a(var11, var12);
                        this.l = var11;
                        this.m = bby.K();
                    } else if (var1 >= var8 && var1 <= var9 && var10 < 0) {
                        var16 = false;
                    }

                    if (var1 >= var5 && var1 <= var6) {
                        this.j = -1.0F;
                        int var23 = this.d();
                        if (var23 < 1) {
                            var23 = 1;
                        }

                        int var13 = (int)((float)((this.h - this.f) * (this.h - this.f)) / this.b());
                        if (var13 < 32) {
                            var13 = 32;
                        }

                        if (var13 > this.h - this.f - 8) {
                            var13 = this.h - this.f - 8;
                        }

                        this.j = this.j / ((float)(this.h - this.f - var13) / var23);
                    } else {
                        this.j = 1.0F;
                    }

                    if (var16) {
                        this.i = var2;
                    } else {
                        this.i = -2.0F;
                    }
                } else {
                    this.i = -2.0F;
                }
            } else if (this.i >= 0.0F) {
                this.k = this.k - (var2 - this.i) * this.j;
                this.i = var2;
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

                    this.k = this.k + var7 * this.b / 2;
                }
            }

            this.i = -1.0F;
        }

        this.f();
        GL11.glDisable(2896);
        GL11.glDisable(2912);
        bpw var17 = bpw.a;
        this.a.P().a(bde.b);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var18 = 32.0F;
        var17.b();
        var17.c(2105376);
        var17.a(this.e, this.h, 0.0, this.e / var18, (this.h + (int)this.k) / var18);
        var17.a(this.g, this.h, 0.0, this.g / var18, (this.h + (int)this.k) / var18);
        var17.a(this.g, this.f, 0.0, this.g / var18, (this.f + (int)this.k) / var18);
        var17.a(this.e, this.f, 0.0, this.e / var18, (this.f + (int)this.k) / var18);
        var17.a();
        int var19 = this.e + 2;
        int var20 = this.f + 4 - (int)this.k;

        for (int var21 = 0; var21 < var4; var21++) {
            int var24 = var20 + var21 * this.b;
            int var26 = this.b - 4;
            if (var24 + this.b <= this.h && var24 - 4 >= this.f) {
                if (this.a(var21)) {
                    int var14 = this.e + 2;
                    int var15 = this.g - 2;
                    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                    GL11.glDisable(3553);
                    var17.b();
                    var17.c(8421504);
                    var17.a(var14, var24 + var26 + 2, 0.0, 0.0, 1.0);
                    var17.a(var15, var24 + var26 + 2, 0.0, 1.0, 1.0);
                    var17.a(var15, var24 - 2, 0.0, 1.0, 0.0);
                    var17.a(var14, var24 - 2, 0.0, 0.0, 0.0);
                    var17.c(0);
                    var17.a(var14 + 1, var24 + var26 + 1, 0.0, 0.0, 1.0);
                    var17.a(var15 - 1, var24 + var26 + 1, 0.0, 1.0, 1.0);
                    var17.a(var15 - 1, var24 - 1, 0.0, 1.0, 0.0);
                    var17.a(var14 + 1, var24 - 1, 0.0, 0.0, 0.0);
                    var17.a();
                    GL11.glEnable(3553);
                }

                this.a(var21, var19, var24, var26, var17);
            }
        }

        GL11.glDisable(2929);
        byte var22 = 4;
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        GL11.glDisable(3008);
        GL11.glShadeModel(7425);
        GL11.glDisable(3553);
        var17.b();
        var17.a(0, 0);
        var17.a(this.e, this.f + var22, 0.0, 0.0, 1.0);
        var17.a(this.g, this.f + var22, 0.0, 1.0, 1.0);
        var17.a(0, 255);
        var17.a(this.g, this.f, 0.0, 1.0, 0.0);
        var17.a(this.e, this.f, 0.0, 0.0, 0.0);
        var17.a();
        var17.b();
        var17.a(0, 255);
        var17.a(this.e, this.h, 0.0, 0.0, 1.0);
        var17.a(this.g, this.h, 0.0, 1.0, 1.0);
        var17.a(0, 0);
        var17.a(this.g, this.h - var22, 0.0, 1.0, 0.0);
        var17.a(this.e, this.h - var22, 0.0, 0.0, 0.0);
        var17.a();
        int var25 = this.d();
        if (var25 > 0) {
            int var27 = (this.h - this.f) * (this.h - this.f) / this.b();
            if (var27 < 32) {
                var27 = 32;
            }

            if (var27 > this.h - this.f - 8) {
                var27 = this.h - this.f - 8;
            }

            int var28 = (int)this.k * (this.h - this.f - var27) / var25 + this.f;
            if (var28 < this.f) {
                var28 = this.f;
            }

            var17.b();
            var17.a(0, 255);
            var17.a(var5, this.h, 0.0, 0.0, 1.0);
            var17.a(var6, this.h, 0.0, 1.0, 1.0);
            var17.a(var6, this.f, 0.0, 1.0, 0.0);
            var17.a(var5, this.f, 0.0, 0.0, 0.0);
            var17.a();
            var17.b();
            var17.a(8421504, 255);
            var17.a(var5, var28 + var27, 0.0, 0.0, 1.0);
            var17.a(var6, var28 + var27, 0.0, 1.0, 1.0);
            var17.a(var6, var28, 0.0, 1.0, 0.0);
            var17.a(var5, var28, 0.0, 0.0, 0.0);
            var17.a();
            var17.b();
            var17.a(12632256, 255);
            var17.a(var5, var28 + var27 - 1, 0.0, 0.0, 1.0);
            var17.a(var6 - 1, var28 + var27 - 1, 0.0, 1.0, 1.0);
            var17.a(var6 - 1, var28, 0.0, 1.0, 0.0);
            var17.a(var5, var28, 0.0, 0.0, 0.0);
            var17.a();
        }

        GL11.glEnable(3553);
        GL11.glShadeModel(7424);
        GL11.glEnable(3008);
        GL11.glDisable(3042);
    }

    protected int e() {
        return this.g - 8;
    }
}

