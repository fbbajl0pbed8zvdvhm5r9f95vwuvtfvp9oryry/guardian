import com.google.common.collect.Sets;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class bgh extends bfc {
    protected static final bwp a = new bwp("textures/gui/container/inventory.png");
    protected int f = 176;
    protected int g = 166;
    public aac h;
    protected int i;
    protected int r;
    private abk u;
    private abk v;
    private boolean w;
    private ado x;
    private int y;
    private int z;
    private abk A;
    private long B;
    private ado C;
    private abk D;
    private long E;
    protected final Set s = Sets.newHashSet();
    protected boolean t;
    private int F;
    private int G;
    private boolean H;
    private int I;
    private long J;
    private abk K;
    private int L;
    private boolean M;
    private ado N;

    public bgh(aac var1) {
        this.h = var1;
        this.H = true;
    }

    @Override
    public void t_() {
        super.t_();
        this.k.h.bo = this.h;
        this.i = (this.l - this.f) / 2;
        this.r = (this.m - this.g) / 2;
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        int var4 = this.i;
        int var5 = this.r;
        this.a(var3, var1, var2);
        GL11.glDisable(32826);
        bbw.a();
        GL11.glDisable(2896);
        GL11.glDisable(2929);
        super.a(var1, var2, var3);
        bbw.c();
        GL11.glPushMatrix();
        GL11.glTranslatef(var4, var5, 0.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glEnable(32826);
        this.u = null;
        short var6 = 240;
        short var7 = 240;
        cbj.a(cbj.c, var6 / 1.0F, var7 / 1.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

        for (int var8 = 0; var8 < this.h.c.size(); var8++) {
            abk var9 = (abk)this.h.c.get(var8);
            this.a(var9);
            if (this.a(var9, var1, var2) && var9.b()) {
                this.u = var9;
                GL11.glDisable(2896);
                GL11.glDisable(2929);
                int var10 = var9.f;
                int var11 = var9.g;
                GL11.glColorMask(true, true, true, false);
                this.a(var10, var11, var10 + 16, var11 + 16, -2130706433, -2130706433);
                GL11.glColorMask(true, true, true, true);
                GL11.glEnable(2896);
                GL11.glEnable(2929);
            }
        }

        this.b(var1, var2);
        zf var15 = this.k.h.bm;
        ado var16 = this.x == null ? var15.q() : this.x;
        if (var16 != null) {
            byte var17 = 8;
            int var20 = this.x == null ? 8 : 16;
            String var12 = null;
            if (this.x != null && this.w) {
                var16 = var16.m();
                var16.b = py.f(var16.b / 2.0F);
            } else if (this.t && this.s.size() > 1) {
                var16 = var16.m();
                var16.b = this.I;
                if (var16.b == 0) {
                    var12 = "" + a.o + "0";
                }
            }

            this.a(var16, var1 - var4 - var17, var2 - var5 - var20, var12);
        }

        if (this.C != null) {
            float var18 = (float)(bby.K() - this.B) / 100.0F;
            if (var18 >= 1.0F) {
                var18 = 1.0F;
                this.C = null;
            }

            int var21 = this.A.f - this.y;
            int var22 = this.A.g - this.z;
            int var13 = this.y + (int)(var21 * var18);
            int var14 = this.z + (int)(var22 * var18);
            this.a(this.C, var13, var14, null);
        }

        GL11.glPopMatrix();
        if (var15.q() == null && this.u != null && this.u.e()) {
            ado var19 = this.u.d();
            this.a(var19, var1, var2);
        }

        GL11.glEnable(2896);
        GL11.glEnable(2929);
        bbw.b();
    }

    private void a(ado var1, int var2, int var3, String var4) {
        GL11.glTranslatef(0.0F, 0.0F, 32.0F);
        this.e = 200.0F;
        j.e = 200.0F;
        j.b(this.q, this.k.P(), var1, var2, var3);
        j.a(this.q, this.k.P(), var1, var2, var3 - (this.x == null ? 0 : 8), var4);
        this.e = 0.0F;
        j.e = 0.0F;
    }

    protected void b(int var1, int var2) {
    }

    protected abstract void a(float f, int i, int j);

    private void a(abk var1) {
        int var2 = var1.f;
        int var3 = var1.g;
        ado var4 = var1.d();
        boolean var5 = false;
        boolean var6 = var1 == this.v && this.x != null && !this.w;
        ado var7 = this.k.h.bm.q();
        String var8 = null;
        if (var1 == this.v && this.x != null && this.w && var4 != null) {
            var4 = var4.m();
            var4.b /= 2;
        } else if (this.t && this.s.contains(var1) && var7 != null) {
            if (this.s.size() == 1) {
                return;
            }

            if (aac.a(var1, var7, true) && this.h.b(var1)) {
                var4 = var7.m();
                var5 = true;
                aac.a(this.s, this.F, var4, var1.d() == null ? 0 : var1.d().b);
                if (var4.b > var4.e()) {
                    var8 = a.o + "" + var4.e();
                    var4.b = var4.e();
                }

                if (var4.b > var1.a()) {
                    var8 = a.o + "" + var1.a();
                    var4.b = var1.a();
                }
            } else {
                this.s.remove(var1);
                this.g();
            }
        }

        this.e = 100.0F;
        j.e = 100.0F;
        if (var4 == null) {
            qu var9 = var1.c();
            if (var9 != null) {
                GL11.glDisable(2896);
                this.k.P().a(bvr.c);
                this.a(var2, var3, var9, 16, 16);
                GL11.glEnable(2896);
                var6 = true;
            }
        }

        if (!var6) {
            if (var5) {
                a(var2, var3, var2 + 16, var3 + 16, -2130706433);
            }

            GL11.glEnable(2929);
            j.b(this.q, this.k.P(), var4, var2, var3);
            j.a(this.q, this.k.P(), var4, var2, var3, var8);
        }

        j.e = 0.0F;
        this.e = 0.0F;
    }

    private void g() {
        ado var1 = this.k.h.bm.q();
        if (var1 != null && this.t) {
            this.I = var1.b;

            for (abk var3 : this.s) {
                ado var4 = var1.m();
                int var5 = var3.d() == null ? 0 : var3.d().b;
                aac.a(this.s, this.F, var4, var5);
                if (var4.b > var4.e()) {
                    var4.b = var4.e();
                }

                if (var4.b > var3.a()) {
                    var4.b = var3.a();
                }

                this.I = this.I - (var4.b - var5);
            }
        }
    }

    private abk c(int var1, int var2) {
        for (int var3 = 0; var3 < this.h.c.size(); var3++) {
            abk var4 = (abk)this.h.c.get(var3);
            if (this.a(var4, var1, var2)) {
                return var4;
            }
        }

        return null;
    }

    @Override
    protected void a(int var1, int var2, int var3) {
        super.a(var1, var2, var3);
        boolean var4 = var3 == this.k.u.ae.i() + 100;
        abk var5 = this.c(var1, var2);
        long var6 = bby.K();
        this.M = this.K == var5 && var6 - this.J < 250L && this.L == var3;
        this.H = false;
        if (var3 == 0 || var3 == 1 || var4) {
            int var8 = this.i;
            int var9 = this.r;
            boolean var10 = var1 < var8 || var2 < var9 || var1 >= var8 + this.f || var2 >= var9 + this.g;
            int var11 = -1;
            if (var5 != null) {
                var11 = var5.e;
            }

            if (var10) {
                var11 = -999;
            }

            if (this.k.u.y && var10 && this.k.h.bm.q() == null) {
                this.k.a((bfc)null);
                return;
            }

            if (var11 != -1) {
                if (this.k.u.y) {
                    if (var5 != null && var5.e()) {
                        this.v = var5;
                        this.x = null;
                        this.w = var3 == 1;
                    } else {
                        this.v = null;
                    }
                } else if (!this.t) {
                    if (this.k.h.bm.q() == null) {
                        if (var3 == this.k.u.ae.i() + 100) {
                            this.a(var5, var11, var3, 3);
                        } else {
                            boolean var12 = var11 != -999 && (Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54));
                            byte var13 = 0;
                            if (var12) {
                                this.N = var5 != null && var5.e() ? var5.d() : null;
                                var13 = 1;
                            } else if (var11 == -999) {
                                var13 = 4;
                            }

                            this.a(var5, var11, var3, var13);
                        }

                        this.H = true;
                    } else {
                        this.t = true;
                        this.G = var3;
                        this.s.clear();
                        if (var3 == 0) {
                            this.F = 0;
                        } else if (var3 == 1) {
                            this.F = 1;
                        }
                    }
                }
            }
        }

        this.K = var5;
        this.J = var6;
        this.L = var3;
    }

    @Override
    protected void a(int var1, int var2, int var3, long var4) {
        abk var6 = this.c(var1, var2);
        ado var7 = this.k.h.bm.q();
        if (this.v != null && this.k.u.y) {
            if (var3 == 0 || var3 == 1) {
                if (this.x == null) {
                    if (var6 != this.v) {
                        this.x = this.v.d().m();
                    }
                } else if (this.x.b > 1 && var6 != null && aac.a(var6, this.x, false)) {
                    long var8 = bby.K();
                    if (this.D == var6) {
                        if (var8 - this.E > 500L) {
                            this.a(this.v, this.v.e, 0, 0);
                            this.a(var6, var6.e, 1, 0);
                            this.a(this.v, this.v.e, 0, 0);
                            this.E = var8 + 750L;
                            this.x.b--;
                        }
                    } else {
                        this.D = var6;
                        this.E = var8;
                    }
                }
            }
        } else if (this.t && var6 != null && var7 != null && var7.b > this.s.size() && aac.a(var6, var7, true) && var6.a(var7) && this.h.b(var6)) {
            this.s.add(var6);
            this.g();
        }
    }

    @Override
    protected void b(int var1, int var2, int var3) {
        abk var4 = this.c(var1, var2);
        int var5 = this.i;
        int var6 = this.r;
        boolean var7 = var1 < var5 || var2 < var6 || var1 >= var5 + this.f || var2 >= var6 + this.g;
        int var8 = -1;
        if (var4 != null) {
            var8 = var4.e;
        }

        if (var7) {
            var8 = -999;
        }

        if (this.M && var4 != null && var3 == 0 && this.h.a(null, var4)) {
            if (n()) {
                if (var4 != null && var4.d != null && this.N != null) {
                    for (abk var14 : this.h.c) {
                        if (var14 != null && var14.a(this.k.h) && var14.e() && var14.d == var4.d && aac.a(var14, this.N, true)) {
                            this.a(var14, var14.e, var3, 1);
                        }
                    }
                }
            } else {
                this.a(var4, var8, var3, 6);
            }

            this.M = false;
            this.J = 0L;
        } else {
            if (this.t && this.G != var3) {
                this.t = false;
                this.s.clear();
                this.H = true;
                return;
            }

            if (this.H) {
                this.H = false;
                return;
            }

            if (this.v != null && this.k.u.y) {
                if (var3 == 0 || var3 == 1) {
                    if (this.x == null && var4 != this.v) {
                        this.x = this.v.d();
                    }

                    boolean var12 = aac.a(var4, this.x, false);
                    if (var8 != -1 && this.x != null && var12) {
                        this.a(this.v, this.v.e, var3, 0);
                        this.a(var4, var8, 0, 0);
                        if (this.k.h.bm.q() != null) {
                            this.a(this.v, this.v.e, var3, 0);
                            this.y = var1 - var5;
                            this.z = var2 - var6;
                            this.A = this.v;
                            this.C = this.x;
                            this.B = bby.K();
                        } else {
                            this.C = null;
                        }
                    } else if (this.x != null) {
                        this.y = var1 - var5;
                        this.z = var2 - var6;
                        this.A = this.v;
                        this.C = this.x;
                        this.B = bby.K();
                    }

                    this.x = null;
                    this.v = null;
                }
            } else if (this.t && !this.s.isEmpty()) {
                this.a(null, -999, aac.d(0, this.F), 5);

                for (abk var10 : this.s) {
                    this.a(var10, var10.e, aac.d(1, this.F), 5);
                }

                this.a(null, -999, aac.d(2, this.F), 5);
            } else if (this.k.h.bm.q() != null) {
                if (var3 == this.k.u.ae.i() + 100) {
                    this.a(var4, var8, var3, 3);
                } else {
                    boolean var9 = var8 != -999 && (Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54));
                    if (var9) {
                        this.N = var4 != null && var4.e() ? var4.d() : null;
                    }

                    this.a(var4, var8, var3, var9 ? 1 : 0);
                }
            }
        }

        if (this.k.h.bm.q() == null) {
            this.J = 0L;
        }

        this.t = false;
    }

    private boolean a(abk var1, int var2, int var3) {
        return this.c(var1.f, var1.g, 16, 16, var2, var3);
    }

    protected boolean c(int var1, int var2, int var3, int var4, int var5, int var6) {
        int var7 = this.i;
        int var8 = this.r;
        var5 -= var7;
        var6 -= var8;
        return var5 >= var1 - 1 && var5 < var1 + var3 + 1 && var6 >= var2 - 1 && var6 < var2 + var4 + 1;
    }

    protected void a(abk var1, int var2, int var3, int var4) {
        if (var1 != null) {
            var2 = var1.e;
        }

        this.k.c.a(this.h.d, var2, var3, var4, this.k.h);
    }

    @Override
    protected void a(char var1, int var2) {
        if (var2 == 1 || var2 == this.k.u.aa.i()) {
            this.k.h.n();
        }

        this.a(var2);
        if (this.u != null && this.u.e()) {
            if (var2 == this.k.u.ae.i()) {
                this.a(this.u, this.u.e, 0, 3);
            } else if (var2 == this.k.u.ac.i()) {
                this.a(this.u, this.u.e, m() ? 1 : 0, 4);
            }
        }
    }

    protected boolean a(int var1) {
        if (this.k.h.bm.q() == null && this.u != null) {
            for (int var2 = 0; var2 < 9; var2++) {
                if (var1 == this.k.u.ar[var2].i()) {
                    this.a(this.u, this.u.e, var2, 2);
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public void b() {
        if (this.k.h != null) {
            this.h.b(this.k.h);
        }
    }

    @Override
    public boolean f() {
        return false;
    }

    @Override
    public void c() {
        super.c();
        if (!this.k.h.aa() || this.k.h.K) {
            this.k.h.n();
        }
    }
}

