import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class nr {
    private static final Logger p = LogManager.getLogger();
    public ru a;
    public int b;
    public int c;
    public int d;
    public int e;
    public int f;
    public int g;
    public int h;
    public int i;
    public double j;
    public double k;
    public double l;
    public int m;
    private double q;
    private double r;
    private double s;
    private boolean t;
    private boolean u;
    private int v;
    private ru w;
    private boolean x;
    public boolean n;
    public Set o = Sets.newHashSet();

    public nr(ru var1, int var2, int var3, boolean var4) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
        this.u = var4;
        this.d = py.c(var1.s * 32.0);
        this.e = py.c(var1.t * 32.0);
        this.f = py.c(var1.u * 32.0);
        this.g = py.d(var1.y * 256.0F / 360.0F);
        this.h = py.d(var1.z * 256.0F / 360.0F);
        this.i = py.d(var1.av() * 256.0F / 360.0F);
    }

    @Override
    public boolean equals(Object var1) {
        return var1 instanceof nr ? ((nr)var1).a.A() == this.a.A() : false;
    }

    @Override
    public int hashCode() {
        return this.a.A();
    }

    public void a(List var1) {
        this.n = false;
        if (!this.t || this.a.e(this.q, this.r, this.s) > 16.0) {
            this.q = this.a.s;
            this.r = this.a.t;
            this.s = this.a.u;
            this.t = true;
            this.n = true;
            this.b(var1);
        }

        if (this.w != this.a.m || this.a.m != null && this.m % 60 == 0) {
            this.w = this.a.m;
            this.a(new im(0, this.a, this.a.m));
        }

        if (this.a instanceof sp && this.m % 10 == 0) {
            sp var25 = (sp)this.a;
            ado var27 = var25.i();
            if (var27 != null && var27.b() instanceof ads) {
                azr var29 = adp.aY.a(var27, this.a.o);

                for (zh var31 : var1) {
                    np var32 = (np)var31;
                    var29.a(var32, var27);
                    gf var33 = adp.aY.c(var27, this.a.o, var32);
                    if (var33 != null) {
                        var32.a.a(var33);
                    }
                }
            }

            this.b();
        } else if (this.m % this.c == 0 || this.a.al || this.a.C().a()) {
            if (this.a.m == null) {
                this.v++;
                int var23 = this.a.as.a(this.a.s);
                int var26 = py.c(this.a.t * 32.0);
                int var28 = this.a.as.a(this.a.u);
                int var5 = py.d(this.a.y * 256.0F / 360.0F);
                int var6 = py.d(this.a.z * 256.0F / 360.0F);
                int var7 = var23 - this.d;
                int var8 = var26 - this.e;
                int var9 = var28 - this.f;
                gf var10 = null;
                boolean var11 = Math.abs(var7) >= 4 || Math.abs(var8) >= 4 || Math.abs(var9) >= 4 || this.m % 60 == 0;
                boolean var12 = Math.abs(var5 - this.g) >= 4 || Math.abs(var6 - this.h) >= 4;
                if (this.m > 0 || this.a instanceof zm) {
                    if (var7 < -128 || var7 >= 128 || var8 < -128 || var8 >= 128 || var9 < -128 || var9 >= 128 || this.v > 400 || this.x) {
                        this.v = 0;
                        var10 = new iy(this.a.A(), var23, var26, var28, (byte)var5, (byte)var6);
                    } else if (var11 && var12) {
                        var10 = new hv(this.a.A(), (byte)var7, (byte)var8, (byte)var9, (byte)var5, (byte)var6);
                    } else if (var11) {
                        var10 = new hu(this.a.A(), (byte)var7, (byte)var8, (byte)var9);
                    } else if (var12) {
                        var10 = new hw(this.a.A(), (byte)var5, (byte)var6);
                    }
                }

                if (this.u) {
                    double var13 = this.a.v - this.j;
                    double var15 = this.a.w - this.k;
                    double var17 = this.a.x - this.l;
                    double var19 = 0.02;
                    double var21 = var13 * var13 + var15 * var15 + var17 * var17;
                    if (var21 > var19 * var19 || var21 > 0.0 && this.a.v == 0.0 && this.a.w == 0.0 && this.a.x == 0.0) {
                        this.j = this.a.v;
                        this.k = this.a.w;
                        this.l = this.a.x;
                        this.a(new in(this.a.A(), this.j, this.k, this.l));
                    }
                }

                if (var10 != null) {
                    this.a(var10);
                }

                this.b();
                if (var11) {
                    this.d = var23;
                    this.e = var26;
                    this.f = var28;
                }

                if (var12) {
                    this.g = var5;
                    this.h = var6;
                }

                this.x = false;
            } else {
                int var2 = py.d(this.a.y * 256.0F / 360.0F);
                int var3 = py.d(this.a.z * 256.0F / 360.0F);
                boolean var4 = Math.abs(var2 - this.g) >= 4 || Math.abs(var3 - this.h) >= 4;
                if (var4) {
                    this.a(new hw(this.a.A(), (byte)var2, (byte)var3));
                    this.g = var2;
                    this.h = var3;
                }

                this.d = this.a.as.a(this.a.s);
                this.e = py.c(this.a.t * 32.0);
                this.f = this.a.as.a(this.a.u);
                this.b();
                this.x = true;
            }

            int var24 = py.d(this.a.av() * 256.0F / 360.0F);
            if (Math.abs(var24 - this.i) >= 4) {
                this.a(new ii(this.a, (byte)var24));
                this.i = var24;
            }

            this.a.al = false;
        }

        this.m++;
        if (this.a.H) {
            this.b(new in(this.a));
            this.a.H = false;
        }
    }

    private void b() {
        ta var1 = this.a.C();
        if (var1.a()) {
            this.b(new il(this.a.A(), var1, false));
        }

        if (this.a instanceof sr) {
            tm var2 = (tm)((sr)this.a).bf();
            Set var3 = var2.b();
            if (!var3.isEmpty()) {
                this.b(new iz(this.a.A(), var3));
            }

            var3.clear();
        }
    }

    public void a(gf var1) {
        for (np var3 : this.o) {
            var3.a.a(var1);
        }
    }

    public void b(gf var1) {
        this.a(var1);
        if (this.a instanceof np) {
            ((np)this.a).a.a(var1);
        }
    }

    public void a() {
        for (np var2 : this.o) {
            var2.d(this.a);
        }
    }

    public void a(np var1) {
        if (this.o.contains(var1)) {
            var1.d(this.a);
            this.o.remove(var1);
        }
    }

    public void b(np var1) {
        if (var1 != this.a) {
            double var2 = var1.s - this.d / 32;
            double var4 = var1.u - this.f / 32;
            if (var2 >= -this.b && var2 <= this.b && var4 >= -this.b && var4 <= this.b) {
                if (!this.o.contains(var1) && (this.d(var1) || this.a.n)) {
                    this.o.add(var1);
                    gf var6 = this.c();
                    var1.a.a(var6);
                    if (!this.a.C().d()) {
                        var1.a.a(new il(this.a.A(), this.a.C(), true));
                    }

                    if (this.a instanceof sr) {
                        tm var7 = (tm)((sr)this.a).bf();
                        Collection var8 = var7.c();
                        if (!var8.isEmpty()) {
                            var1.a.a(new iz(this.a.A(), var8));
                        }
                    }

                    this.j = this.a.v;
                    this.k = this.a.w;
                    this.l = this.a.x;
                    if (this.u && !(var6 instanceof gm)) {
                        var1.a.a(new in(this.a.A(), this.a.v, this.a.w, this.a.x));
                    }

                    if (this.a.m != null) {
                        var1.a.a(new im(0, this.a, this.a.m));
                    }

                    if (this.a instanceof ss && ((ss)this.a).bP() != null) {
                        var1.a.a(new im(1, this.a, ((ss)this.a).bP()));
                    }

                    if (this.a instanceof sr) {
                        for (int var10 = 0; var10 < 5; var10++) {
                            ado var13 = ((sr)this.a).p(var10);
                            if (var13 != null) {
                                var1.a.a(new io(this.a.A(), var10, var13));
                            }
                        }
                    }

                    if (this.a instanceof zh) {
                        zh var11 = (zh)this.a;
                        if (var11.bp()) {
                            var1.a.a(new id(var11, new cw(this.a)));
                        }
                    }

                    if (this.a instanceof sr) {
                        sr var12 = (sr)this.a;

                        for (rq var9 : var12.aS()) {
                            var1.a.a(new jb(this.a.A(), var9));
                        }
                    }
                }
            } else if (this.o.contains(var1)) {
                this.o.remove(var1);
                var1.d(this.a);
            }
        }
    }

    private boolean d(np var1) {
        return var1.u().t().a(var1, this.a.ah, this.a.aj);
    }

    public void b(List var1) {
        for (int var2 = 0; var2 < var1.size(); var2++) {
            this.b((np)var1.get(var2));
        }
    }

    private gf c() {
        if (this.a.K) {
            p.warn("Fetching addPacket for removed entity");
        }

        if (this.a instanceof xj) {
            return new gj(this.a, 2, 1);
        }

        if (this.a instanceof np) {
            return new go((zh)this.a);
        }

        if (this.a instanceof xk) {
            xk var9 = (xk)this.a;
            return new gj(this.a, 10, var9.r().a());
        }

        if (this.a instanceof xh) {
            return new gj(this.a, 1);
        }

        if (this.a instanceof rs || this.a instanceof wz) {
            this.i = py.d(this.a.av() * 256.0F / 360.0F);
            return new gm((sr)this.a);
        }

        if (this.a instanceof xd) {
            zh var8 = ((xd)this.a).b;
            return new gj(this.a, 90, var8 != null ? var8.A() : this.a.A());
        }

        if (this.a instanceof zm) {
            ru var7 = ((zm)this.a).c;
            return new gj(this.a, 60, var7 != null ? var7.A() : this.a.A());
        }

        if (this.a instanceof zt) {
            return new gj(this.a, 61);
        }

        if (this.a instanceof zy) {
            return new gj(this.a, 73, ((zy)this.a).j());
        }

        if (this.a instanceof zx) {
            return new gj(this.a, 75);
        }

        if (this.a instanceof zw) {
            return new gj(this.a, 65);
        }

        if (this.a instanceof zn) {
            return new gj(this.a, 72);
        }

        if (this.a instanceof zp) {
            return new gj(this.a, 76);
        }

        if (this.a instanceof zo) {
            zo var6 = (zo)this.a;
            gj var11 = null;
            byte var3 = 63;
            if (this.a instanceof zs) {
                var3 = 64;
            } else if (this.a instanceof zz) {
                var3 = 66;
            }

            if (var6.a != null) {
                var11 = new gj(this.a, var3, ((zo)this.a).a.A());
            } else {
                var11 = new gj(this.a, var3, 0);
            }

            var11.d((int)(var6.b * 8000.0));
            var11.e((int)(var6.c * 8000.0));
            var11.f((int)(var6.d * 8000.0));
            return var11;
        } else if (this.a instanceof zv) {
            return new gj(this.a, 62);
        } else if (this.a instanceof xx) {
            return new gj(this.a, 50);
        } else if (this.a instanceof wy) {
            return new gj(this.a, 51);
        } else if (this.a instanceof xi) {
            xi var5 = (xi)this.a;
            return new gj(this.a, 70, aju.b(var5.f()) | var5.a << 16);
        } else if (this.a instanceof sx) {
            return new gn((sx)this.a);
        } else if (this.a instanceof sp) {
            sp var4 = (sp)this.a;
            gj var10 = new gj(this.a, 71, var4.a.b());
            var10.a(py.d(var4.b * 32));
            var10.b(py.d(var4.c * 32));
            var10.c(py.d(var4.d * 32));
            return var10;
        } else if (this.a instanceof sq) {
            sq var1 = (sq)this.a;
            gj var2 = new gj(this.a, 77);
            var2.a(py.d(var1.b * 32));
            var2.b(py.d(var1.c * 32));
            var2.c(py.d(var1.d * 32));
            return var2;
        } else if (this.a instanceof sm) {
            return new gk((sm)this.a);
        } else {
            throw new IllegalArgumentException("Don't know how to add " + this.a.getClass() + "!");
        }
    }

    public void c(np var1) {
        if (this.o.contains(var1)) {
            this.o.remove(var1);
            var1.d(this.a);
        }
    }
}

