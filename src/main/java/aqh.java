import java.util.List;

public class aqh extends aqi implements aqg {
    private ado[] a = new ado[5];
    private String f;
    private int g = -1;

    @Override
    public void a(ea var1) {
        super.a(var1);
        ei var2 = var1.c("Items", 10);
        this.a = new ado[this.k_()];
        if (var1.b("CustomName", 8)) {
            this.f = var1.j("CustomName");
        }

        this.g = var1.f("TransferCooldown");

        for (int var3 = 0; var3 < var2.c(); var3++) {
            ea var4 = var2.b(var3);
            byte var5 = var4.d("Slot");
            if (var5 >= 0 && var5 < this.a.length) {
                this.a[var5] = ado.a(var4);
            }
        }
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        ei var2 = new ei();

        for (int var3 = 0; var3 < this.a.length; var3++) {
            if (this.a[var3] != null) {
                ea var4 = new ea();
                var4.a("Slot", (byte)var3);
                this.a[var3].b(var4);
                var2.a(var4);
            }
        }

        var1.a("Items", var2);
        var1.a("TransferCooldown", this.g);
        if (this.d()) {
            var1.a("CustomName", this.f);
        }
    }

    @Override
    public void f() {
        super.f();
    }

    @Override
    public int k_() {
        return this.a.length;
    }

    @Override
    public ado a(int var1) {
        return this.a[var1];
    }

    @Override
    public ado a(int var1, int var2) {
        if (this.a[var1] != null) {
            if (this.a[var1].b <= var2) {
                ado var4 = this.a[var1];
                this.a[var1] = null;
                return var4;
            }

            ado var3 = this.a[var1].a(var2);
            if (this.a[var1].b == 0) {
                this.a[var1] = null;
            }

            return var3;
        } else {
            return null;
        }
    }

    @Override
    public ado b(int var1) {
        if (this.a[var1] != null) {
            ado var2 = this.a[var1];
            this.a[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void a(int var1, ado var2) {
        this.a[var1] = var2;
        if (var2 != null && var2.b > this.e()) {
            var2.b = this.e();
        }
    }

    @Override
    public String b_() {
        return this.d() ? this.f : "container.hopper";
    }

    @Override
    public boolean d() {
        return this.f != null && this.f.length() > 0;
    }

    public void a(String var1) {
        this.f = var1;
    }

    @Override
    public int e() {
        return 64;
    }

    @Override
    public boolean a(zh var1) {
        return this.b.r(this.c) != this ? false : !(var1.e(this.c.n() + 0.5, this.c.o() + 0.5, this.c.p() + 0.5) > 64.0);
    }

    @Override
    public void g() {
    }

    @Override
    public void l_() {
    }

    @Override
    public boolean b(int var1, ado var2) {
        return true;
    }

    @Override
    public void n() {
        if (this.b != null && !this.b.C) {
            this.g--;
            if (!this.p()) {
                this.d(0);
                this.o();
            }
        }
    }

    public boolean o() {
        if (this.b != null && !this.b.C) {
            if (!this.p() && ame.c(this.v())) {
                boolean var1 = false;
                if (!this.q()) {
                    var1 = this.D();
                }

                if (!this.r()) {
                    var1 = a(this) || var1;
                }

                if (var1) {
                    this.d(8);
                    this.f();
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    private boolean q() {
        for (ado var4 : this.a) {
            if (var4 != null) {
                return false;
            }
        }

        return true;
    }

    private boolean r() {
        for (ado var4 : this.a) {
            if (var4 == null || var4.b != var4.e()) {
                return false;
            }
        }

        return true;
    }

    private boolean D() {
        qq var1 = this.E();
        if (var1 == null) {
            return false;
        }

        de var2 = ame.b(this.v()).c();
        if (this.a(var1, var2)) {
            return false;
        }

        for (int var3 = 0; var3 < this.k_(); var3++) {
            if (this.a(var3) != null) {
                ado var4 = this.a(var3).m();
                ado var5 = a(var1, this.a(var3, 1), var2);
                if (var5 == null || var5.b == 0) {
                    var1.f();
                    return true;
                }

                this.a(var3, var4);
            }
        }

        return false;
    }

    private boolean a(qq var1, de var2) {
        if (var1 instanceof rf) {
            rf var3 = (rf)var1;
            int[] var4 = var3.a(var2);

            for (int var5 = 0; var5 < var4.length; var5++) {
                ado var6 = var3.a(var4[var5]);
                if (var6 == null || var6.b != var6.e()) {
                    return false;
                }
            }
        } else {
            int var7 = var1.k_();

            for (int var8 = 0; var8 < var7; var8++) {
                ado var9 = var1.a(var8);
                if (var9 == null || var9.b != var9.e()) {
                    return false;
                }
            }
        }

        return true;
    }

    private static boolean b(qq var0, de var1) {
        if (var0 instanceof rf) {
            rf var2 = (rf)var0;
            int[] var3 = var2.a(var1);

            for (int var4 = 0; var4 < var3.length; var4++) {
                if (var2.a(var3[var4]) != null) {
                    return false;
                }
            }
        } else {
            int var5 = var0.k_();

            for (int var6 = 0; var6 < var5; var6++) {
                if (var0.a(var6) != null) {
                    return false;
                }
            }
        }

        return true;
    }

    public static boolean a(aqg var0) {
        qq var1 = b(var0);
        if (var1 != null) {
            de var2 = de.a;
            if (b(var1, var2)) {
                return false;
            }

            if (var1 instanceof rf) {
                rf var3 = (rf)var1;
                int[] var4 = var3.a(var2);

                for (int var5 = 0; var5 < var4.length; var5++) {
                    if (a(var0, var1, var4[var5], var2)) {
                        return true;
                    }
                }
            } else {
                int var7 = var1.k_();

                for (int var8 = 0; var8 < var7; var8++) {
                    if (a(var0, var1, var8, var2)) {
                        return true;
                    }
                }
            }
        } else {
            xj var6 = a(var0.aG(), var0.aH(), var0.aI() + 1.0, var0.aJ());
            if (var6 != null) {
                return a(var0, var6);
            }
        }

        return false;
    }

    private static boolean a(aqg var0, qq var1, int var2, de var3) {
        ado var4 = var1.a(var2);
        if (var4 != null && b(var1, var4, var2, var3)) {
            ado var5 = var4.m();
            ado var6 = a(var0, var1.a(var2, 1), null);
            if (var6 == null || var6.b == 0) {
                var1.f();
                return true;
            }

            var1.a(var2, var5);
        }

        return false;
    }

    public static boolean a(qq var0, xj var1) {
        boolean var2 = false;
        if (var1 == null) {
            return false;
        }

        ado var3 = var1.f().m();
        ado var4 = a(var0, var3, null);
        if (var4 != null && var4.b != 0) {
            var1.a(var4);
        } else {
            var2 = true;
            var1.E();
        }

        return var2;
    }

    public static ado a(qq var0, ado var1, de var2) {
        if (var0 instanceof rf && var2 != null) {
            rf var6 = (rf)var0;
            int[] var7 = var6.a(var2);

            for (int var5 = 0; var5 < var7.length && var1 != null && var1.b > 0; var5++) {
                var1 = c(var0, var1, var7[var5], var2);
            }
        } else {
            int var3 = var0.k_();

            for (int var4 = 0; var4 < var3 && var1 != null && var1.b > 0; var4++) {
                var1 = c(var0, var1, var4, var2);
            }
        }

        if (var1 != null && var1.b == 0) {
            var1 = null;
        }

        return var1;
    }

    private static boolean a(qq var0, ado var1, int var2, de var3) {
        return !var0.b(var2, var1) ? false : !(var0 instanceof rf) || ((rf)var0).a(var2, var1, var3);
    }

    private static boolean b(qq var0, ado var1, int var2, de var3) {
        return !(var0 instanceof rf) || ((rf)var0).b(var2, var1, var3);
    }

    private static ado c(qq var0, ado var1, int var2, de var3) {
        ado var4 = var0.a(var2);
        if (a(var0, var1, var2, var3)) {
            boolean var5 = false;
            if (var4 == null) {
                var0.a(var2, var1);
                var1 = null;
                var5 = true;
            } else if (a(var4, var1)) {
                int var6 = var1.e() - var4.b;
                int var7 = Math.min(var1.b, var6);
                var1.b -= var7;
                var4.b += var7;
                var5 = var7 > 0;
            }

            if (var5) {
                if (var0 instanceof aqh) {
                    ((aqh)var0).d(8);
                    var0.f();
                }

                var0.f();
            }
        }

        return var1;
    }

    private qq E() {
        de var1 = ame.b(this.v());
        return b(this.aG(), this.c.n() + var1.f(), this.c.o() + var1.g(), this.c.p() + var1.h());
    }

    public static qq b(aqg var0) {
        return b(var0.aG(), var0.aH(), var0.aI() + 1.0, var0.aJ());
    }

    public static xj a(ahn var0, double var1, double var3, double var5) {
        List var7 = var0.a(xj.class, new bbd(var1, var3, var5, var1 + 1.0, var3 + 1.0, var5 + 1.0), sf.f);
        return var7.size() > 0 ? (xj)var7.get(0) : null;
    }

    public static qq b(ahn var0, double var1, double var3, double var5) {
        qq var7 = null;
        int var8 = py.c(var1);
        int var9 = py.c(var3);
        int var10 = py.c(var5);
        cw var11 = new cw(var8, var9, var10);
        app var12 = var0.r(new cw(var8, var9, var10));
        if (var12 != null && var12 instanceof qq) {
            var7 = (qq)var12;
            if (var7 instanceof apu) {
                aju var13 = var0.c(new cw(var8, var9, var10));
                if (var13 instanceof akk) {
                    var7 = ((akk)var13).m(var0, var11);
                }
            }
        }

        if (var7 == null) {
            List var14 = var0.a((ru)null, new bbd(var1, var3, var5, var1 + 1.0, var3 + 1.0, var5 + 1.0), sf.h);
            if (var14 != null && var14.size() > 0) {
                var7 = (qq)var14.get(var0.r.nextInt(var14.size()));
            }
        }

        return var7;
    }

    private static boolean a(ado var0, ado var1) {
        if (var0.b() != var1.b()) {
            return false;
        } else if (var0.k() != var1.k()) {
            return false;
        } else {
            return var0.b > var0.e() ? false : ado.a(var0, var1);
        }
    }

    @Override
    public double aH() {
        return this.c.n();
    }

    @Override
    public double aI() {
        return this.c.o();
    }

    @Override
    public double aJ() {
        return this.c.p();
    }

    public void d(int var1) {
        this.g = var1;
    }

    public boolean p() {
        return this.g > 0;
    }

    @Override
    public String m() {
        return "minecraft:hopper";
    }

    @Override
    public aac a(zf var1) {
        return new aax(var1, this);
    }

    @Override
    public int a_(int var1) {
        return 0;
    }

    @Override
    public void b(int var1, int var2) {
    }

    @Override
    public int i() {
        return 0;
    }
}

