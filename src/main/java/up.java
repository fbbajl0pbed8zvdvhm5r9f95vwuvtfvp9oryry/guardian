import com.google.common.collect.Lists;
import java.util.List;

public class up extends ue {
    private sz a;
    private double b;
    private azo c;
    private vx d;
    private boolean e;
    private List f = Lists.newArrayList();

    public up(sz var1, double var2, boolean var4) {
        this.a = var1;
        this.b = var2;
        this.e = var4;
        this.a(1);
    }

    @Override
    public boolean a() {
        this.f();
        if (this.e && this.a.o.w()) {
            return false;
        }

        vy var1 = this.a.o.ae().a(new cw(this.a), 0);
        if (var1 == null) {
            return false;
        }

        this.d = this.a(var1);
        if (this.d == null) {
            return false;
        }

        boolean var2 = this.a.o().c();
        this.a.o().b(false);
        this.c = this.a.o().a(this.d.d());
        this.a.o().b(var2);
        if (this.c != null) {
            return true;
        }

        bbg var3 = vw.a(this.a, 10, 7, new bbg(this.d.d().n(), this.d.d().o(), this.d.d().p()));
        if (var3 == null) {
            return false;
        }

        this.a.o().b(false);
        this.c = this.a.o().a(var3.a, var3.b, var3.c);
        this.a.o().b(var2);
        return this.c != null;
    }

    @Override
    public boolean b() {
        if (this.a.o().g()) {
            return false;
        }

        float var1 = this.a.M + 4.0F;
        return this.a.b(this.d.d()) > var1 * var1;
    }

    @Override
    public void c() {
        this.a.o().a(this.c, this.b);
    }

    @Override
    public void d() {
        if (this.a.o().g() || this.a.b(this.d.d()) < 16.0) {
            this.f.add(this.d);
        }
    }

    private vx a(vy var1) {
        vx var2 = null;
        int var3 = Integer.MAX_VALUE;

        for (vx var6 : var1.f()) {
            int var7 = var6.b(py.c(this.a.s), py.c(this.a.t), py.c(this.a.u));
            if (var7 < var3 && !this.a(var6)) {
                var2 = var6;
                var3 = var7;
            }
        }

        return var2;
    }

    private boolean a(vx var1) {
        for (vx var3 : this.f) {
            if (var1.d().equals(var3.d())) {
                return true;
            }
        }

        return false;
    }

    private void f() {
        if (this.f.size() > 15) {
            this.f.remove(0);
        }
    }
}

