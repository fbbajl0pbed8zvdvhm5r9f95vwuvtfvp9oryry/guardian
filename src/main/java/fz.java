import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class fz {
    private fz a;
    private a b;
    private Boolean c;
    private Boolean d;
    private Boolean e;
    private Boolean f;
    private Boolean g;
    private ft h;
    private fx i;
    private String j;
    private static final fz k = new ga();

    public a a() {
        return this.b == null ? this.o().a() : this.b;
    }

    public boolean b() {
        return this.c == null ? this.o().b() : this.c;
    }

    public boolean c() {
        return this.d == null ? this.o().c() : this.d;
    }

    public boolean d() {
        return this.f == null ? this.o().d() : this.f;
    }

    public boolean e() {
        return this.e == null ? this.o().e() : this.e;
    }

    public boolean f() {
        return this.g == null ? this.o().f() : this.g;
    }

    public boolean g() {
        return this.c == null && this.d == null && this.f == null && this.e == null && this.g == null && this.b == null && this.h == null && this.i == null;
    }

    public ft h() {
        return this.h == null ? this.o().h() : this.h;
    }

    public fx i() {
        return this.i == null ? this.o().i() : this.i;
    }

    public String j() {
        return this.j == null ? this.o().j() : this.j;
    }

    public fz a(a var1) {
        this.b = var1;
        return this;
    }

    public fz a(Boolean var1) {
        this.c = var1;
        return this;
    }

    public fz b(Boolean var1) {
        this.d = var1;
        return this;
    }

    public fz c(Boolean var1) {
        this.f = var1;
        return this;
    }

    public fz d(Boolean var1) {
        this.e = var1;
        return this;
    }

    public fz e(Boolean var1) {
        this.g = var1;
        return this;
    }

    public fz a(ft var1) {
        this.h = var1;
        return this;
    }

    public fz a(fx var1) {
        this.i = var1;
        return this;
    }

    public fz a(String var1) {
        this.j = var1;
        return this;
    }

    public fz a(fz var1) {
        this.a = var1;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public String k() {
        if (this.g()) {
            return this.a != null ? this.a.k() : "";
        }

        StringBuilder var1 = new StringBuilder();
        if (this.a() != null) {
            var1.append(this.a());
        }

        if (this.b()) {
            var1.append(a.r);
        }

        if (this.c()) {
            var1.append(a.u);
        }

        if (this.e()) {
            var1.append(a.t);
        }

        if (this.f()) {
            var1.append(a.q);
        }

        if (this.d()) {
            var1.append(a.s);
        }

        return var1.toString();
    }

    private fz o() {
        return this.a == null ? k : this.a;
    }

    @Override
    public String toString() {
        return "Style{hasParent="
            + (this.a != null)
            + ", color="
            + this.b
            + ", bold="
            + this.c
            + ", italic="
            + this.d
            + ", underlined="
            + this.e
            + ", obfuscated="
            + this.g
            + ", clickEvent="
            + this.h()
            + ", hoverEvent="
            + this.i()
            + ", insertion="
            + this.j()
            + '}';
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (!(var1 instanceof fz)) {
            return false;
        }

        fz var2 = (fz)var1;
        return this.b() == var2.b()
            && this.a() == var2.a()
            && this.c() == var2.c()
            && this.f() == var2.f()
            && this.d() == var2.d()
            && this.e() == var2.e()
            && (this.h() != null ? this.h().equals(var2.h()) : var2.h() == null)
            && (this.i() != null ? this.i().equals(var2.i()) : var2.i() == null)
            && (this.j() != null ? this.j().equals(var2.j()) : var2.j() == null);
    }

    @Override
    public int hashCode() {
        int var1 = this.b.hashCode();
        var1 = 31 * var1 + this.c.hashCode();
        var1 = 31 * var1 + this.d.hashCode();
        var1 = 31 * var1 + this.e.hashCode();
        var1 = 31 * var1 + this.f.hashCode();
        var1 = 31 * var1 + this.g.hashCode();
        var1 = 31 * var1 + this.h.hashCode();
        var1 = 31 * var1 + this.i.hashCode();
        return 31 * var1 + this.j.hashCode();
    }

    public fz m() {
        fz var1 = new fz();
        var1.c = this.c;
        var1.d = this.d;
        var1.f = this.f;
        var1.e = this.e;
        var1.g = this.g;
        var1.b = this.b;
        var1.h = this.h;
        var1.i = this.i;
        var1.a = this.a;
        var1.j = this.j;
        return var1;
    }

    public fz n() {
        fz var1 = new fz();
        var1.a(this.b());
        var1.b(this.c());
        var1.c(this.d());
        var1.d(this.e());
        var1.e(this.f());
        var1.a(this.a());
        var1.a(this.h());
        var1.a(this.i());
        var1.a(this.j());
        return var1;
    }
}

