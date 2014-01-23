import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.HashSet;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bpd {
    private bpx x;
    public ahn a;
    private int y = -1;
    private static bpw z = bpw.a;
    public static int b;
    public int c;
    public int d;
    public int e;
    public int f;
    public int g;
    public int h;
    public int i;
    public int j;
    public int k;
    public boolean l;
    public boolean[] m = new boolean[ahf.values().length];
    public int n;
    public int o;
    public int p;
    public boolean q;
    public bbd r;
    public int s;
    public boolean t = true;
    public boolean u;
    public int v;
    private boolean A;
    public List w = Lists.newArrayList();
    private List B;
    private int C;

    public bpd(ahn var1, List var2, int var3, int var4, int var5, int var6) {
        this.a = var1;
        this.x = null;
        this.B = var2;
        this.y = var6;
        this.c = -999;
        this.a(var3, var4, var5);
        this.q = false;
    }

    public void a(int var1, int var2, int var3) {
        if (var1 != this.c || var2 != this.d || var3 != this.e) {
            this.a();
            this.c = var1;
            this.d = var2;
            this.e = var3;
            this.n = var1 + 8;
            this.o = var2 + 8;
            this.p = var3 + 8;
            this.i = var1 & 1023;
            this.j = var2;
            this.k = var3 & 1023;
            this.f = var1 - this.i;
            this.g = var2 - this.j;
            this.h = var3 - this.k;
            float var4 = 6.0F;
            this.r = new bbd(var1 - var4, var2 - var4, var3 - var4, var1 + 16 + var4, var2 + 16 + var4, var3 + 16 + var4);
            GL11.glNewList(this.y + ahf.values().length, 4864);
            btp.a(new bbd(this.i - var4, this.j - var4, this.k - var4, this.i + 16 + var4, this.j + 16 + var4, this.k + 16 + var4));
            GL11.glEndList();
            this.e();
        }
    }

    private void f() {
        GL11.glTranslatef(this.i, this.j, this.k);
    }

    public void a(sr var1) {
        if (this.q) {
            this.q = false;
            cw var2 = new cw(this.c, this.d, this.e);
            cw var3 = var2.a(16, 16, 16);

            for (int var4 = 0; var4 < ahf.values().length; var4++) {
                this.m[var4] = true;
            }

            HashSet var24 = Sets.newHashSet();
            var24.addAll(this.w);
            this.w.clear();
            bby var5 = bby.B();
            sr var6 = var5.i;
            int var7 = py.c(var6.s);
            int var8 = py.c(var6.t);
            int var9 = py.c(var6.u);
            byte var10 = 1;
            aic var11 = new aic(this.a, var2.a(-var10, -var10, -var10), var3.a(var10, var10, var10), var10);
            if (!var11.V()) {
                b++;
                bqe.a.b(var11);
                this.C = 0;
                this.x = null;
                ahf[] var12 = ahf.values();

                for (int var13 = 0; var13 < ahf.values().length; var13++) {
                    ahf var14 = var12[var13];
                    boolean var15 = false;
                    boolean var16 = false;
                    boolean var17 = false;

                    for (int var18 = var2.o(); var18 < var3.o(); var18++) {
                        for (int var19 = var2.p(); var19 < var3.p(); var19++) {
                            for (int var20 = var2.n(); var20 < var3.n(); var20++) {
                                cw var21 = new cw(var20, var18, var19);
                                aju var22 = var11.c(var21);
                                if (var22.o() != ayc.a) {
                                    if (!var17) {
                                        var17 = true;
                                        this.a(var14);
                                    }

                                    if (var13 == 0 && var22.v()) {
                                        app var23 = var11.r(var21);
                                        if (bsa.a.a(var23)) {
                                            this.w.add(var23);
                                        }
                                    }

                                    ahf var27 = var22.i();
                                    if (var27.ordinal() > var14.ordinal()) {
                                        var15 = true;
                                    } else if (var27 == var14) {
                                        var16 |= bqe.a.b(var22, var21);
                                    }
                                }
                            }
                        }
                    }

                    if (var16) {
                        this.m[var14.ordinal()] = false;
                    }

                    if (var17) {
                        this.a(var14, var1);
                    } else {
                        var16 = false;
                    }

                    if (!var15) {
                        break;
                    }
                }

                bqe.a.a();
            }

            HashSet var25 = Sets.newHashSet();
            var25.addAll(this.w);
            var25.removeAll(var24);
            this.B.addAll(var25);
            var24.removeAll(this.w);
            this.B.removeAll(var24);
            this.A = true;
        }
    }

    private void a(ahf var1) {
        GL11.glNewList(this.y + var1.ordinal(), 4864);
        GL11.glPushMatrix();
        this.f();
        float var2 = 1.000001F;
        GL11.glTranslatef(-8.0F, -8.0F, -8.0F);
        GL11.glScalef(var2, var2, var2);
        GL11.glTranslatef(8.0F, 8.0F, 8.0F);
        z.b();
        z.b(-this.c, -this.d, -this.e);
    }

    private void a(ahf var1, sr var2) {
        if (var1 == ahf.d && !this.m[var1.ordinal()]) {
            this.x = z.a((float)var2.s, (float)var2.t, (float)var2.u);
        }

        this.C = this.C + z.a();
        GL11.glPopMatrix();
        GL11.glEndList();
        z.b(0.0, 0.0, 0.0);
    }

    public void b(sr var1) {
        if (this.x != null && !this.m[ahf.d.ordinal()]) {
            this.a(ahf.d);
            z.a(this.x);
            this.a(ahf.d, var1);
        }
    }

    public float a(ru var1) {
        float var2 = (float)(var1.s - this.n);
        float var3 = (float)(var1.t - this.o);
        float var4 = (float)(var1.u - this.p);
        return var2 * var2 + var3 * var3 + var4 * var4;
    }

    public void a() {
        for (int var1 = 0; var1 < ahf.values().length; var1++) {
            this.m[var1] = true;
        }

        this.l = false;
        this.A = false;
        this.x = null;
    }

    public void b() {
        this.a();
        this.a = null;
    }

    public int a(int var1) {
        if (!this.l) {
            return -1;
        } else {
            return !this.m[var1] ? this.y + var1 : -1;
        }
    }

    public void a(bsm var1) {
        this.l = var1.a(this.r);
    }

    public void c() {
        GL11.glCallList(this.y + ahf.values().length);
    }

    public boolean d() {
        if (!this.A) {
            return false;
        }

        for (int var1 = 0; var1 < ahf.values().length; var1++) {
            if (!this.m[var1]) {
                return false;
            }
        }

        return true;
    }

    public void e() {
        this.q = true;
    }
}

