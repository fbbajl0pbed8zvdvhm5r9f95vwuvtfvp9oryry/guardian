import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.TreeMap;

public class vy {
    private ahn a;
    private final List b = Lists.newArrayList();
    private cw c = cw.a;
    private cw d = cw.a;
    private int e;
    private int f;
    private int g;
    private int h;
    private int i;
    private TreeMap j = new TreeMap();
    private List k = Lists.newArrayList();
    private int l;

    public vy() {
    }

    public vy(ahn var1) {
        this.a = var1;
    }

    public void a(ahn var1) {
        this.a = var1;
    }

    public void a(int var1) {
        this.g = var1;
        this.m();
        this.l();
        if (var1 % 20 == 0) {
            this.k();
        }

        if (var1 % 30 == 0) {
            this.j();
        }

        int var2 = this.h / 10;
        if (this.l < var2 && this.b.size() > 20 && this.a.r.nextInt(7000) == 0) {
            bbg var3 = this.a(this.d, 2, 4, 2);
            if (var3 != null) {
                ws var4 = new ws(this.a);
                var4.b(var3.a, var3.b, var3.c);
                this.a.d(var4);
                this.l++;
            }
        }
    }

    private bbg a(cw var1, int var2, int var3, int var4) {
        for (int var5 = 0; var5 < 10; var5++) {
            cw var6 = var1.a(this.a.r.nextInt(16) - 8, this.a.r.nextInt(6) - 3, this.a.r.nextInt(16) - 8);
            if (this.a(var6) && this.a(new cw(var2, var3, var4), var6)) {
                return new bbg(var6.n(), var6.o(), var6.p());
            }
        }

        return null;
    }

    private boolean a(cw var1, cw var2) {
        if (!ahn.a(this.a, var2.b())) {
            return false;
        }

        int var3 = var2.n() - var1.n() / 2;
        int var4 = var2.p() - var1.p() / 2;

        for (int var5 = var3; var5 < var3 + var1.n(); var5++) {
            for (int var6 = var2.o(); var6 < var2.o() + var1.o(); var6++) {
                for (int var7 = var4; var7 < var4 + var1.p(); var7++) {
                    if (this.a.c(new cw(var5, var6, var7)).r()) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    private void j() {
        List var1 = this.a
            .a(ws.class, new bbd(this.d.n() - this.e, this.d.o() - 4, this.d.p() - this.e, this.d.n() + this.e, this.d.o() + 4, this.d.p() + this.e));
        this.l = var1.size();
    }

    private void k() {
        List var1 = this.a
            .a(yw.class, new bbd(this.d.n() - this.e, this.d.o() - 4, this.d.p() - this.e, this.d.n() + this.e, this.d.o() + 4, this.d.p() + this.e));
        this.h = var1.size();
        if (this.h == 0) {
            this.j.clear();
        }
    }

    public cw a() {
        return this.d;
    }

    public int b() {
        return this.e;
    }

    public int c() {
        return this.b.size();
    }

    public int d() {
        return this.g - this.f;
    }

    public int e() {
        return this.h;
    }

    public boolean a(cw var1) {
        return this.d.e(var1) < this.e * this.e;
    }

    public List f() {
        return this.b;
    }

    public vx b(cw var1) {
        vx var2 = null;
        int var3 = Integer.MAX_VALUE;

        for (vx var5 : this.b) {
            int var6 = var5.a(var1);
            if (var6 < var3) {
                var2 = var5;
                var3 = var6;
            }
        }

        return var2;
    }

    public vx c(cw var1) {
        vx var2 = null;
        int var3 = Integer.MAX_VALUE;

        for (vx var5 : this.b) {
            int var6 = var5.a(var1);
            if (var6 > 256) {
                var6 *= 1000;
            } else {
                var6 = var5.c();
            }

            if (var6 < var3) {
                var2 = var5;
                var3 = var6;
            }
        }

        return var2;
    }

    public vx e(cw var1) {
        if (this.d.e(var1) > this.e * this.e) {
            return null;
        }

        for (vx var3 : this.b) {
            if (var3.d().n() == var1.n() && var3.d().p() == var1.p() && Math.abs(var3.d().o() - var1.o()) <= 1) {
                return var3;
            }
        }

        return null;
    }

    public void a(vx var1) {
        this.b.add(var1);
        this.c = this.c.a(var1.d());
        this.n();
        this.f = var1.h();
    }

    public boolean g() {
        return this.b.isEmpty();
    }

    public void a(sr var1) {
        for (vz var3 : this.k) {
            if (var3.a == var1) {
                var3.b = this.g;
                return;
            }
        }

        this.k.add(new vz(this, var1, this.g));
    }

    public sr b(sr var1) {
        double var2 = Double.MAX_VALUE;
        vz var4 = null;

        for (int var5 = 0; var5 < this.k.size(); var5++) {
            vz var6 = (vz)this.k.get(var5);
            double var7 = var6.a.f(var1);
            if (!(var7 > var2)) {
                var4 = var6;
                var2 = var7;
            }
        }

        return var4 != null ? var4.a : null;
    }

    public zh c(sr var1) {
        double var2 = Double.MAX_VALUE;
        zh var4 = null;

        for (String var6 : this.j.keySet()) {
            if (this.d(var6)) {
                zh var7 = this.a.a(var6);
                if (var7 != null) {
                    double var8 = var7.f(var1);
                    if (!(var8 > var2)) {
                        var4 = var7;
                        var2 = var8;
                    }
                }
            }
        }

        return var4;
    }

    private void l() {
        Iterator var1 = this.k.iterator();

        while (var1.hasNext()) {
            vz var2 = (vz)var1.next();
            if (!var2.a.aa() || Math.abs(this.g - var2.b) > 300) {
                var1.remove();
            }
        }
    }

    private void m() {
        boolean var1 = false;
        boolean var2 = this.a.r.nextInt(50) == 0;
        Iterator var3 = this.b.iterator();

        while (var3.hasNext()) {
            vx var4 = (vx)var3.next();
            if (var2) {
                var4.a();
            }

            if (!this.f(var4.d()) || Math.abs(this.g - var4.h()) > 1200) {
                this.c = this.c.a(var4.d().a(-1));
                var1 = true;
                var4.a(true);
                var3.remove();
            }
        }

        if (var1) {
            this.n();
        }
    }

    private boolean f(cw var1) {
        return this.a.c(var1) == ajz.ao;
    }

    private void n() {
        int var1 = this.b.size();
        if (var1 == 0) {
            this.d = new cw(0, 0, 0);
            this.e = 0;
        } else {
            this.d = new cw(this.c.n() / var1, this.c.o() / var1, this.c.p() / var1);
            int var2 = 0;

            for (vx var4 : this.b) {
                var2 = Math.max(var4.a(this.d), var2);
            }

            this.e = Math.max(32, (int)Math.sqrt(var2) + 1);
        }
    }

    public int a(String var1) {
        Integer var2 = (Integer)this.j.get(var1);
        return var2 != null ? var2 : 0;
    }

    public int a(String var1, int var2) {
        int var3 = this.a(var1);
        int var4 = py.a(var3 + var2, -30, 10);
        this.j.put(var1, var4);
        return var4;
    }

    public boolean d(String var1) {
        return this.a(var1) <= -15;
    }

    public void a(ea var1) {
        this.h = var1.f("PopSize");
        this.e = var1.f("Radius");
        this.l = var1.f("Golems");
        this.f = var1.f("Stable");
        this.g = var1.f("Tick");
        this.i = var1.f("MTick");
        this.d = new cw(var1.f("CX"), var1.f("CY"), var1.f("CZ"));
        this.c = new cw(var1.f("ACX"), var1.f("ACY"), var1.f("ACZ"));
        ei var2 = var1.c("Doors", 10);

        for (int var3 = 0; var3 < var2.c(); var3++) {
            ea var4 = var2.b(var3);
            vx var5 = new vx(new cw(var4.f("X"), var4.f("Y"), var4.f("Z")), var4.f("IDX"), var4.f("IDZ"), var4.f("TS"));
            this.b.add(var5);
        }

        ei var6 = var1.c("Players", 10);

        for (int var7 = 0; var7 < var6.c(); var7++) {
            ea var8 = var6.b(var7);
            this.j.put(var8.j("Name"), var8.f("S"));
        }
    }

    public void b(ea var1) {
        var1.a("PopSize", this.h);
        var1.a("Radius", this.e);
        var1.a("Golems", this.l);
        var1.a("Stable", this.f);
        var1.a("Tick", this.g);
        var1.a("MTick", this.i);
        var1.a("CX", this.d.n());
        var1.a("CY", this.d.o());
        var1.a("CZ", this.d.p());
        var1.a("ACX", this.c.n());
        var1.a("ACY", this.c.o());
        var1.a("ACZ", this.c.p());
        ei var2 = new ei();

        for (vx var4 : this.b) {
            ea var5 = new ea();
            var5.a("X", var4.d().n());
            var5.a("Y", var4.d().o());
            var5.a("Z", var4.d().p());
            var5.a("IDX", var4.f());
            var5.a("IDZ", var4.g());
            var5.a("TS", var4.h());
            var2.a(var5);
        }

        var1.a("Doors", var2);
        ei var7 = new ei();

        for (String var9 : this.j.keySet()) {
            ea var6 = new ea();
            var6.a("Name", var9);
            var6.a("S", (Integer)this.j.get(var9));
            var7.a(var6);
        }

        var1.a("Players", var7);
    }

    public void h() {
        this.i = this.g;
    }

    public boolean i() {
        return this.i == 0 || this.g - this.i >= 3600;
    }

    public void b(int var1) {
        for (String var3 : this.j.keySet()) {
            this.a(var3, var1);
        }
    }
}

