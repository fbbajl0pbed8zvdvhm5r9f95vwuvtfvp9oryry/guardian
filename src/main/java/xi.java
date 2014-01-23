import com.google.common.collect.Lists;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class xi extends ru {
    private aju e;
    public int a;
    public int b;
    public boolean c = true;
    private boolean f;
    private boolean g;
    private int h = 40;
    private float i = 2.0F;
    public ea d;

    public xi(ahn var1) {
        super(var1);
    }

    public xi(ahn var1, double var2, double var4, double var6, aju var8) {
        this(var1, var2, var4, var6, var8, 0);
    }

    public xi(ahn var1, double var2, double var4, double var6, aju var8, int var9) {
        super(var1);
        this.e = var8;
        this.a = var9;
        this.k = true;
        this.a(0.98F, 0.98F);
        this.L = this.N / 2.0F;
        this.b(var2, var4, var6);
        this.v = 0.0;
        this.w = 0.0;
        this.x = 0.0;
        this.p = var2;
        this.q = var4;
        this.r = var6;
    }

    @Override
    protected boolean f_() {
        return false;
    }

    @Override
    protected void c() {
    }

    @Override
    public boolean U() {
        return !this.K;
    }

    @Override
    public void m_() {
        if (this.e.o() == ayc.a) {
            this.E();
        } else {
            this.p = this.s;
            this.q = this.t;
            this.r = this.u;
            this.b++;
            this.w -= 0.04F;
            this.d(this.v, this.w, this.x);
            this.v *= 0.98F;
            this.w *= 0.98F;
            this.x *= 0.98F;
            if (!this.o.C) {
                cw var1 = new cw(this);
                if (this.b == 1) {
                    if (this.o.c(var1) != this.e) {
                        this.E();
                        return;
                    }

                    this.o.h(var1);
                }

                if (this.D) {
                    this.v *= 0.7F;
                    this.x *= 0.7F;
                    this.w *= -0.5;
                    if (this.o.c(var1) != ajz.M) {
                        this.E();
                        if (!this.f && this.o.a(this.e, var1, true, de.b, null, null) && !alo.l(this.o, var1.b()) && this.o.d(var1, this.e, this.a, 3)) {
                            if (this.e instanceof alo) {
                                ((alo)this.e).a(this.o, var1, this.a);
                            }

                            if (this.d != null && this.e instanceof aln) {
                                app var2 = this.o.r(var1);
                                if (var2 != null) {
                                    ea var3 = new ea();
                                    var2.b(var3);

                                    for (String var5 : this.d.c()) {
                                        ep var6 = this.d.a(var5);
                                        if (!var5.equals("x") && !var5.equals("y") && !var5.equals("z")) {
                                            var3.a(var5, var6.b());
                                        }
                                    }

                                    var2.a(var3);
                                    var2.f();
                                }
                            }
                        } else if (this.c && !this.f) {
                            this.a(new ado(this.e, 1, this.e.a(this.a)), 0.0F);
                        }
                    }
                } else if (this.b > 100 && !this.o.C && (var1.o() < 1 || var1.o() > 256) || this.b > 600) {
                    if (this.c) {
                        this.a(new ado(this.e, 1, this.e.a(this.a)), 0.0F);
                    }

                    this.E();
                }
            }
        }
    }

    @Override
    public void e(float var1, float var2) {
        if (this.g) {
            int var3 = py.f(var1 - 1.0F);
            if (var3 > 0) {
                ArrayList var4 = Lists.newArrayList(this.o.b(this, this.C));
                boolean var5 = this.e == ajz.bQ;
                ri var6 = var5 ? ri.m : ri.n;

                for (ru var8 : var4) {
                    var8.a(var6, Math.min(py.d(var3 * this.i), this.h));
                }

                if (var5 && this.Z.nextFloat() < 0.05F + var3 * 0.05) {
                    int var9 = this.a >> 2;
                    int var11 = this.a & 3;
                    if (++var9 > 2) {
                        this.f = true;
                    } else {
                        this.a = var11 | var9 << 2;
                    }
                }
            }
        }
    }

    @Override
    protected void b(ea var1) {
        var1.a("Tile", (byte)aju.b(this.e));
        var1.a("TileID", aju.b(this.e));
        String var2 = aju.c.c(this.e);
        var1.a("Block", var2 == null ? "" : var2);
        var1.a("Data", (byte)this.a);
        var1.a("Time", (byte)this.b);
        var1.a("DropItem", this.c);
        var1.a("HurtEntities", this.g);
        var1.a("FallHurtAmount", this.i);
        var1.a("FallHurtMax", this.h);
        if (this.d != null) {
            var1.a("TileEntityData", this.d);
        }
    }

    @Override
    protected void a(ea var1) {
        if (var1.b("Block", 8)) {
            this.e = aju.b(var1.j("Block"));
        } else if (var1.b("TileID", 99)) {
            this.e = aju.e(var1.f("TileID"));
        } else {
            this.e = aju.e(var1.d("Tile") & 255);
        }

        this.a = var1.d("Data") & 255;
        this.b = var1.d("Time") & 255;
        if (var1.b("HurtEntities", 99)) {
            this.g = var1.n("HurtEntities");
            this.i = var1.h("FallHurtAmount");
            this.h = var1.f("FallHurtMax");
        } else if (this.e == ajz.bQ) {
            this.g = true;
        }

        if (var1.b("DropItem", 99)) {
            this.c = var1.n("DropItem");
        }

        if (var1.b("TileEntityData", 10)) {
            this.d = var1.m("TileEntityData");
        }

        if (this.e == null || this.e.o() == ayc.a) {
            this.e = ajz.m;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float Z() {
        return 0.0F;
    }

    @Environment(EnvType.CLIENT)
    public ahn e() {
        return this.o;
    }

    public void a(boolean var1) {
        this.g = var1;
    }

    @Override
    public void a(j var1) {
        super.a(var1);
        var1.a("Immitating block ID", aju.b(this.e));
        var1.a("Immitating block data", this.a);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean aA() {
        return false;
    }

    public aju f() {
        return this.e;
    }
}

