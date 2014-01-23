import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aqf extends aqi implements rf {
    private static final int[] a = new int[]{0};
    private static final int[] f = new int[]{2, 1};
    private static final int[] g = new int[]{1};
    private ado[] h = new ado[3];
    private int i;
    private int j;
    private int k;
    private int l;
    private String m;

    @Override
    public int k_() {
        return this.h.length;
    }

    @Override
    public ado a(int var1) {
        return this.h[var1];
    }

    @Override
    public ado a(int var1, int var2) {
        if (this.h[var1] != null) {
            if (this.h[var1].b <= var2) {
                ado var4 = this.h[var1];
                this.h[var1] = null;
                return var4;
            }

            ado var3 = this.h[var1].a(var2);
            if (this.h[var1].b == 0) {
                this.h[var1] = null;
            }

            return var3;
        } else {
            return null;
        }
    }

    @Override
    public ado b(int var1) {
        if (this.h[var1] != null) {
            ado var2 = this.h[var1];
            this.h[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void a(int var1, ado var2) {
        this.h[var1] = var2;
        if (var2 != null && var2.b > this.e()) {
            var2.b = this.e();
        }

        if (var1 == 0) {
            this.l = this.a(var2);
            this.k = 0;
            this.f();
        }
    }

    @Override
    public String b_() {
        return this.d() ? this.m : "container.furnace";
    }

    @Override
    public boolean d() {
        return this.m != null && this.m.length() > 0;
    }

    public void a(String var1) {
        this.m = var1;
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        ei var2 = var1.c("Items", 10);
        this.h = new ado[this.k_()];

        for (int var3 = 0; var3 < var2.c(); var3++) {
            ea var4 = var2.b(var3);
            byte var5 = var4.d("Slot");
            if (var5 >= 0 && var5 < this.h.length) {
                this.h[var5] = ado.a(var4);
            }
        }

        this.i = var1.e("BurnTime");
        this.k = var1.e("CookTime");
        this.k = var1.e("CookTimeTotal");
        this.j = b(this.h[1]);
        if (var1.b("CustomName", 8)) {
            this.m = var1.j("CustomName");
        }
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("BurnTime", (short)this.i);
        var1.a("CookTime", (short)this.k);
        var1.a("CookTimeTotal", (short)this.l);
        ei var2 = new ei();

        for (int var3 = 0; var3 < this.h.length; var3++) {
            if (this.h[var3] != null) {
                ea var4 = new ea();
                var4.a("Slot", (byte)var3);
                this.h[var3].b(var4);
                var2.a(var4);
            }
        }

        var1.a("Items", var2);
        if (this.d()) {
            var1.a("CustomName", this.m);
        }
    }

    @Override
    public int e() {
        return 64;
    }

    public boolean o() {
        return this.i > 0;
    }

    @Environment(EnvType.CLIENT)
    public static boolean a(qq var0) {
        return var0.a_(0) > 0;
    }

    @Override
    public void n() {
        boolean var1 = this.o();
        boolean var2 = false;
        if (this.o()) {
            this.i--;
        }

        if (!this.b.C) {
            if (this.o() || this.h[1] != null && this.h[0] != null) {
                if (!this.o() && this.q()) {
                    this.j = this.i = b(this.h[1]);
                    if (this.o()) {
                        var2 = true;
                        if (this.h[1] != null) {
                            this.h[1].b--;
                            if (this.h[1].b == 0) {
                                adm var3 = this.h[1].b().t();
                                this.h[1] = var3 != null ? new ado(var3) : null;
                            }
                        }
                    }
                }

                if (this.o() && this.q()) {
                    this.k++;
                    if (this.k == this.l) {
                        this.k = 0;
                        this.l = this.a(this.h[0]);
                        this.p();
                        var2 = true;
                    }
                } else {
                    this.k = 0;
                }
            } else if (!this.o() && this.k > 0) {
                this.k = py.a(this.k - 2, 0, this.l);
            }

            if (var1 != this.o()) {
                var2 = true;
                alv.a(this.o(), this.b, this.c);
            }
        }

        if (var2) {
            this.f();
        }
    }

    public int a(ado var1) {
        return 200;
    }

    private boolean q() {
        if (this.h[0] == null) {
            return false;
        } else {
            ado var1 = afk.a().a(this.h[0]);
            if (var1 == null) {
                return false;
            } else if (this.h[2] == null) {
                return true;
            } else if (!this.h[2].a(var1)) {
                return false;
            } else {
                return this.h[2].b < this.e() && this.h[2].b < this.h[2].e() ? true : this.h[2].b < var1.e();
            }
        }
    }

    public void p() {
        if (this.q()) {
            ado var1 = afk.a().a(this.h[0]);
            if (this.h[2] == null) {
                this.h[2] = var1.m();
            } else if (this.h[2].b() == var1.b()) {
                this.h[2].b++;
            }

            this.h[0].b--;
            if (this.h[0].b <= 0) {
                this.h[0] = null;
            }
        }
    }

    public static int b(ado var0) {
        if (var0 == null) {
            return 0;
        }

        adm var1 = var0.b();
        if (var1 instanceof abs && aju.a(var1) != ajz.a) {
            aju var2 = aju.a(var1);
            if (var2 == ajz.bx) {
                return 150;
            }

            if (var2.o() == ayc.d) {
                return 300;
            }

            if (var2 == ajz.ci) {
                return 16000;
            }
        }

        if (var1 instanceof acr && ((acr)var1).j().equals("WOOD")) {
            return 200;
        } else if (var1 instanceof aer && ((aer)var1).j().equals("WOOD")) {
            return 200;
        } else if (var1 instanceof adl && ((adl)var1).i().equals("WOOD")) {
            return 200;
        } else if (var1 == adp.y) {
            return 100;
        } else if (var1 == adp.h) {
            return 1600;
        } else if (var1 == adp.at) {
            return 20000;
        } else if (var1 == adm.a(ajz.g)) {
            return 100;
        } else {
            return var1 == adp.bj ? 2400 : 0;
        }
    }

    public static boolean c(ado var0) {
        return b(var0) > 0;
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
        if (var1 == 2) {
            return false;
        } else {
            return var1 == 1 ? c(var2) : true;
        }
    }

    @Override
    public int[] a(de var1) {
        if (var1 == de.a) {
            return f;
        } else {
            return var1 == de.b ? a : g;
        }
    }

    @Override
    public boolean a(int var1, ado var2, de var3) {
        return this.b(var1, var2);
    }

    @Override
    public boolean b(int var1, ado var2, de var3) {
        return var3 != de.a || var1 != 1 || var2.b() == adp.ar;
    }

    @Override
    public String m() {
        return "minecraft:furnace";
    }

    @Override
    public aac a(zf var1) {
        return new aav(var1, this);
    }

    @Override
    public int a_(int var1) {
        switch (var1) {
            case 0:
                return this.i;
            case 1:
                return this.j;
            case 2:
                return this.k;
            case 3:
                return this.l;
            default:
                return 0;
        }
    }

    @Override
    public void b(int var1, int var2) {
        switch (var1) {
            case 0:
                this.i = var2;
                break;
            case 1:
                this.j = var2;
                break;
            case 2:
                this.k = var2;
                break;
            case 3:
                this.l = var2;
        }
    }

    @Override
    public int i() {
        return 4;
    }
}

