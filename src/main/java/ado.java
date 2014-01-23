import com.google.common.collect.HashMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import java.io.Serializable;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public final class ado {
    public static final DecimalFormat a = new DecimalFormat("#.###");
    public int b;
    public int c;
    private adm e;
    public ea d;
    private int f;
    private sp g;
    private aju h = null;
    private boolean i = false;

    public ado(aju var1) {
        this(var1, 1);
    }

    public ado(aju var1, int var2) {
        this(var1, var2, 0);
    }

    public ado(aju var1, int var2, int var3) {
        this(adm.a(var1), var2, var3);
    }

    public ado(adm var1) {
        this(var1, 1);
    }

    public ado(adm var1, int var2) {
        this(var1, var2, 0);
    }

    public ado(adm var1, int var2, int var3) {
        this.e = var1;
        this.b = var2;
        this.f = var3;
        if (this.f < 0) {
            this.f = 0;
        }
    }

    public static ado a(ea var0) {
        ado var1 = new ado();
        var1.c(var0);
        return var1.b() != null ? var1 : null;
    }

    private ado() {
    }

    public ado a(int var1) {
        ado var2 = new ado(this.e, var1, this.f);
        if (this.d != null) {
            var2.d = (ea)this.d.b();
        }

        this.b -= var1;
        return var2;
    }

    public adm b() {
        return this.e;
    }

    @Environment(EnvType.CLIENT)
    public qu c() {
        return this.b().j(this);
    }

    @Environment(EnvType.CLIENT)
    public int d() {
        return this.b().d();
    }

    public boolean a(zh var1, ahn var2, cw var3, de var4, float var5, float var6, float var7) {
        boolean var8 = this.b().a(this, var1, var2, var3, var4, var5, var6, var7);
        if (var8) {
            var1.a(pg.E[adm.b(this.e)], 1);
        }

        return var8;
    }

    public float a(aju var1) {
        return this.b().a(this, var1);
    }

    public ado a(ahn var1, zh var2) {
        return this.b().a(this, var1, var2);
    }

    public ado b(ahn var1, zh var2) {
        return this.b().b(this, var1, var2);
    }

    public ea b(ea var1) {
        var1.a("id", adm.e.c(this.e));
        var1.a("Count", (byte)this.b);
        var1.a("Damage", (short)this.f);
        if (this.d != null) {
            var1.a("tag", this.d);
        }

        return var1;
    }

    public void c(ea var1) {
        if (var1.b("id", 8)) {
            this.e = adm.d(var1.j("id"));
        } else {
            this.e = adm.d(var1.e("id"));
        }

        this.b = var1.d("Count");
        this.f = var1.e("Damage");
        if (this.f < 0) {
            this.f = 0;
        }

        if (var1.b("tag", 10)) {
            this.d = var1.m("tag");
        }
    }

    public int e() {
        return this.b().m();
    }

    public boolean f() {
        return this.e() > 1 && (!this.g() || !this.i());
    }

    public boolean g() {
        return this.e.o() <= 0 ? false : !this.p() || !this.q().n("Unbreakable");
    }

    public boolean h() {
        return this.e.n();
    }

    public boolean i() {
        return this.g() && this.f > 0;
    }

    public int j() {
        return this.f;
    }

    public int k() {
        return this.f;
    }

    public void b(int var1) {
        this.f = var1;
        if (this.f < 0) {
            this.f = 0;
        }
    }

    public int l() {
        return this.e.o();
    }

    public boolean a(int var1, Random var2) {
        if (!this.g()) {
            return false;
        }

        if (var1 > 0) {
            int var3 = agf.a(agd.s.A, this);
            int var4 = 0;

            for (int var5 = 0; var3 > 0 && var5 < var1; var5++) {
                if (agb.a(this, var3, var2)) {
                    var4++;
                }
            }

            var1 -= var4;
            if (var1 <= 0) {
                return false;
            }
        }

        this.f += var1;
        return this.f > this.l();
    }

    public void a(int var1, sr var2) {
        if (!(var2 instanceof zh) || !((zh)var2).bE.d) {
            if (this.g()) {
                if (this.a(var1, var2.aK())) {
                    var2.a(this);
                    this.b--;
                    if (var2 instanceof zh) {
                        zh var3 = (zh)var2;
                        var3.a(pg.F[adm.b(this.e)], 1);
                        if (this.b == 0 && this.b() instanceof abx) {
                            var3.bH();
                        }
                    }

                    if (this.b < 0) {
                        this.b = 0;
                    }

                    this.f = 0;
                }
            }
        }
    }

    public void a(sr var1, zh var2) {
        boolean var3 = this.e.a(this, var1, var2);
        if (var3) {
            var2.a(pg.E[adm.b(this.e)], 1);
        }
    }

    public void a(ahn var1, aju var2, cw var3, zh var4) {
        boolean var5 = this.e.a(this, var1, var2, var3, var4);
        if (var5) {
            var4.a(pg.E[adm.b(this.e)], 1);
        }
    }

    public boolean b(aju var1) {
        return this.e.b(var1);
    }

    public boolean a(zh var1, sr var2) {
        return this.e.a(this, var1, var2);
    }

    public ado m() {
        ado var1 = new ado(this.e, this.b, this.f);
        if (this.d != null) {
            var1.d = (ea)this.d.b();
        }

        return var1;
    }

    public static boolean a(ado var0, ado var1) {
        if (var0 == null && var1 == null) {
            return true;
        } else if (var0 == null || var1 == null) {
            return false;
        } else {
            return var0.d == null && var1.d != null ? false : var0.d == null || var0.d.equals(var1.d);
        }
    }

    public static boolean b(ado var0, ado var1) {
        if (var0 == null && var1 == null) {
            return true;
        } else {
            return var0 != null && var1 != null ? var0.d(var1) : false;
        }
    }

    private boolean d(ado var1) {
        if (this.b != var1.b) {
            return false;
        } else if (this.e != var1.e) {
            return false;
        } else if (this.f != var1.f) {
            return false;
        } else {
            return this.d == null && var1.d != null ? false : this.d == null || this.d.equals(var1.d);
        }
    }

    public static boolean c(ado var0, ado var1) {
        if (var0 == null && var1 == null) {
            return true;
        } else {
            return var0 != null && var1 != null ? var0.a(var1) : false;
        }
    }

    public boolean a(ado var1) {
        return this.e == var1.e && this.f == var1.f;
    }

    public String a() {
        return this.e.a(this);
    }

    public static ado b(ado var0) {
        return var0 == null ? null : var0.m();
    }

    @Override
    public String toString() {
        return this.b + "x" + this.e.a() + "@" + this.f;
    }

    public void a(ahn var1, ru var2, int var3, boolean var4) {
        if (this.c > 0) {
            this.c--;
        }

        this.e.a(this, var1, var2, var3, var4);
    }

    public void a(ahn var1, zh var2, int var3) {
        var2.a(pg.D[adm.b(this.e)], var3);
        this.e.d(this, var1, var2);
    }

    public int n() {
        return this.b().d_(this);
    }

    public aes o() {
        return this.b().d(this);
    }

    public void b(ahn var1, zh var2, int var3) {
        this.b().a(this, var1, var2, var3);
    }

    public boolean p() {
        return this.d != null;
    }

    public ea q() {
        return this.d;
    }

    public ei r() {
        return this.d == null ? null : this.d.c("ench", 10);
    }

    public void d(ea var1) {
        this.d = var1;
    }

    public String s() {
        String var1 = this.b().n(this);
        if (this.d != null && this.d.b("display", 10)) {
            ea var2 = this.d.m("display");
            if (var2.b("Name", 8)) {
                var1 = var2.j("Name");
            }
        }

        return var1;
    }

    public ado c(String var1) {
        if (this.d == null) {
            this.d = new ea();
        }

        if (!this.d.b("display", 10)) {
            this.d.a("display", new ea());
        }

        this.d.m("display").a("Name", var1);
        return this;
    }

    public void t() {
        if (this.d != null) {
            if (this.d.b("display", 10)) {
                ea var1 = this.d.m("display");
                var1.o("Name");
                if (var1.d()) {
                    this.d.o("display");
                    if (this.d.d()) {
                        this.d((ea)null);
                    }
                }
            }
        }
    }

    public boolean u() {
        if (this.d == null) {
            return false;
        } else {
            return !this.d.b("display", 10) ? false : this.d.m("display").b("Name", 8);
        }
    }

    public aeb w() {
        return this.b().f(this);
    }

    @Environment(EnvType.CLIENT)
    public List a(zh var1, boolean var2) {
        ArrayList var3 = Lists.newArrayList();
        Serializable var4 = this.s();
        if (this.u()) {
            var4 = a.u + var4 + a.v;
        }

        if (var2) {
            String var5 = "";
            if (var4.length() > 0) {
                var4 = var4 + " (";
                var5 = ")";
            }

            int var6 = adm.b(this.e);
            if (this.h()) {
                var4 = var4 + String.format("#%04d/%d%s", var6, this.f, var5);
            } else {
                var4 = var4 + String.format("#%04d%s", var6, var5);
            }
        } else if (!this.u() && this.e == adp.aY) {
            var4 = var4 + " #" + this.f;
        }

        var3.add(var4);
        this.e.a(this, var1, var3, var2);
        if (this.p()) {
            ei var13 = this.r();
            if (var13 != null) {
                for (int var15 = 0; var15 < var13.c(); var15++) {
                    short var7 = var13.b(var15).e("id");
                    short var8 = var13.b(var15).e("lvl");
                    if (agd.c(var7) != null) {
                        var3.add(agd.c(var7).d(var8));
                    }
                }
            }

            if (this.d.b("display", 10)) {
                ea var16 = this.d.m("display");
                if (var16.b("color", 3)) {
                    if (var2) {
                        var3.add("Color: #" + Integer.toHexString(var16.f("color")).toUpperCase());
                    } else {
                        var3.add(a.u + dw.a("item.dyed"));
                    }
                }

                if (var16.b("Lore") == 9) {
                    ei var19 = var16.c("Lore", 8);
                    if (var19.c() > 0) {
                        for (int var22 = 0; var22 < var19.c(); var22++) {
                            var3.add(a.f + "" + a.u + var19.f(var22));
                        }
                    }
                }
            }
        }

        Multimap var14 = this.D();
        if (!var14.isEmpty()) {
            var3.add("");

            for (Entry var20 : var14.entries()) {
                tf var23 = (tf)var20.getValue();
                double var9 = var23.d();
                if (var23.a() == adm.f) {
                    var9 += agf.a(this, sv.a);
                }

                double var11;
                if (var23.c() != 1 && var23.c() != 2) {
                    var11 = var9;
                } else {
                    var11 = var9 * 100.0;
                }

                if (var9 > 0.0) {
                    var3.add(a.j + dw.a("attribute.modifier.plus." + var23.c(), a.format(var11), dw.a("attribute.name." + (String)var20.getKey())));
                } else if (var9 < 0.0) {
                    var11 *= -1.0;
                    var3.add(a.m + dw.a("attribute.modifier.take." + var23.c(), a.format(var11), dw.a("attribute.name." + (String)var20.getKey())));
                }
            }
        }

        if (this.p() && this.q().n("Unbreakable")) {
            var3.add(a.j + dw.a("item.unbreakable"));
        }

        if (this.p() && this.d.b("CanDestroy", 9)) {
            ei var18 = this.d.c("CanDestroy", 8);
            if (var18.c() > 0) {
                var3.add("");
                var3.add(a.h + dw.a("item.canBreak"));

                for (int var21 = 0; var21 < var18.c(); var21++) {
                    aju var24 = aju.b(var18.f(var21));
                    if (var24 != null) {
                        var3.add(a.i + var24.F());
                    } else {
                        var3.add(a.i + "missingno");
                    }
                }
            }
        }

        if (var2) {
            if (this.i()) {
                var3.add("Durability: " + (this.l() - this.j()) + " / " + this.l());
            }

            var3.add(a.i + adm.e.c(this.e));
        }

        return var3;
    }

    @Environment(EnvType.CLIENT)
    public boolean v() {
        return this.b().e(this);
    }

    public boolean x() {
        return !this.b().e_(this) ? false : !this.y();
    }

    public void a(agd var1, int var2) {
        if (this.d == null) {
            this.d(new ea());
        }

        if (!this.d.b("ench", 9)) {
            this.d.a("ench", new ei());
        }

        ei var3 = this.d.c("ench", 10);
        ea var4 = new ea();
        var4.a("id", (short)var1.A);
        var4.a("lvl", (short)((byte)var2));
        var3.a(var4);
    }

    public boolean y() {
        return this.d != null && this.d.b("ench", 9);
    }

    public void a(String var1, ep var2) {
        if (this.d == null) {
            this.d(new ea());
        }

        this.d.a(var1, var2);
    }

    public boolean z() {
        return this.b().v();
    }

    public boolean A() {
        return this.g != null;
    }

    public void a(sp var1) {
        this.g = var1;
    }

    public sp B() {
        return this.g;
    }

    public int C() {
        return this.p() && this.d.b("RepairCost", 3) ? this.d.f("RepairCost") : 0;
    }

    public void c(int var1) {
        if (!this.p()) {
            this.d = new ea();
        }

        this.d.a("RepairCost", var1);
    }

    public Multimap D() {
        Multimap var1;
        if (this.p() && this.d.b("AttributeModifiers", 9)) {
            var1 = HashMultimap.create();
            ei var2 = this.d.c("AttributeModifiers", 10);

            for (int var3 = 0; var3 < var2.c(); var3++) {
                ea var4 = var2.b(var3);
                tf var5 = yk.a(var4);
                if (var5 != null && var5.a().getLeastSignificantBits() != 0L && var5.a().getMostSignificantBits() != 0L) {
                    var1.put(var4.j("AttributeName"), var5);
                }
            }
        } else {
            var1 = this.b().k();
        }

        return var1;
    }

    public void a(adm var1) {
        this.e = var1;
    }

    public fv E() {
        fv var1 = new gc("[").a(this.s()).a("]");
        if (this.e != null) {
            ea var2 = new ea();
            this.b(var2);
            var1.b().a(new fx(fy.c, new gc(var2.toString())));
            var1.b().a(this.w().e);
        }

        return var1;
    }

    public boolean c(aju var1) {
        if (var1 == this.h) {
            return this.i;
        }

        this.h = var1;
        if (this.p() && this.d.b("CanDestroy", 9)) {
            ei var2 = this.d.c("CanDestroy", 8);

            for (int var3 = 0; var3 < var2.c(); var3++) {
                aju var4 = aju.b(var2.f(var3));
                if (var4 == var1) {
                    this.i = true;
                    return true;
                }
            }
        }

        this.i = false;
        return false;
    }
}

