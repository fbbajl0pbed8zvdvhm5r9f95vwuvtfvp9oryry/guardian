import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class apo extends aqi implements qq {
    public static final rp[][] a = new rp[][]{{rp.c, rp.e}, {rp.m, rp.j}, {rp.g}, {rp.l}};
    @Environment(EnvType.CLIENT)
    private long f;
    @Environment(EnvType.CLIENT)
    private float g;
    private boolean h;
    private int i = -1;
    private int j;
    private int k;
    private ado l;
    private String m;

    @Override
    public void n() {
        if (this.b.J() % 80L == 0L) {
            this.E();
            this.D();
        }
    }

    private void D() {
        if (this.h && this.i > 0 && !this.b.C && this.j > 0) {
            double var1 = this.i * 10 + 10;
            byte var3 = 0;
            if (this.i >= 4 && this.j == this.k) {
                var3 = 1;
            }

            int var4 = this.c.n();
            int var5 = this.c.o();
            int var6 = this.c.p();
            bbd var7 = new bbd(var4, var5, var6, var4 + 1, var5 + 1, var6 + 1).b(var1, var1, var1).a(0.0, this.b.T(), 0.0);
            List var8 = this.b.a(zh.class, var7);

            for (zh var10 : var8) {
                var10.c(new rq(this.j, 180, var3, true));
            }

            if (this.i >= 4 && this.j != this.k && this.k > 0) {
                for (zh var12 : var8) {
                    var12.c(new rq(this.k, 180, 0, true));
                }
            }
        }
    }

    private void E() {
        int var1 = this.i;
        int var2 = this.c.n();
        int var3 = this.c.o();
        int var4 = this.c.p();
        if (!this.b.j(this.c.a())) {
            this.h = false;
            this.i = 0;
        } else {
            this.h = true;
            this.i = 0;

            for (int var5 = 1; var5 <= 4; this.i = var5++) {
                int var6 = var3 - var5;
                if (var6 < 0) {
                    break;
                }

                boolean var7 = true;

                for (int var8 = var2 - var5; var8 <= var2 + var5 && var7; var8++) {
                    for (int var9 = var4 - var5; var9 <= var4 + var5; var9++) {
                        aju var10 = this.b.c(new cw(var8, var6, var9));
                        if (var10 != ajz.bE && var10 != ajz.R && var10 != ajz.ah && var10 != ajz.S) {
                            var7 = false;
                            break;
                        }
                    }
                }

                if (!var7) {
                    break;
                }
            }

            if (this.i == 0) {
                this.h = false;
            }
        }

        if (!this.b.C && this.i == 4 && var1 < this.i) {
            for (zh var12 : this.b.a(zh.class, new bbd(var2, var3, var4, var2, var3 - 4, var4).b(10.0, 5.0, 10.0))) {
                var12.a(ot.K);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public float o() {
        if (!this.h) {
            return 0.0F;
        }

        int var1 = (int)(this.b.J() - this.f);
        this.f = this.b.J();
        if (var1 > 1) {
            this.g -= var1 / 40.0F;
            if (this.g < 0.0F) {
                this.g = 0.0F;
            }
        }

        this.g += 0.025F;
        if (this.g > 1.0F) {
            this.g = 1.0F;
        }

        return this.g;
    }

    @Override
    public gf s() {
        ea var1 = new ea();
        this.b(var1);
        return new gs(this.c, 3, var1);
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        this.j = var1.f("Primary");
        this.k = var1.f("Secondary");
        this.i = var1.f("Levels");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public double t() {
        return 65536.0;
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("Primary", this.j);
        var1.a("Secondary", this.k);
        var1.a("Levels", this.i);
    }

    @Override
    public int k_() {
        return 1;
    }

    @Override
    public ado a(int var1) {
        return var1 == 0 ? this.l : null;
    }

    @Override
    public ado a(int var1, int var2) {
        if (var1 != 0 || this.l == null) {
            return null;
        } else if (var2 >= this.l.b) {
            ado var3 = this.l;
            this.l = null;
            return var3;
        } else {
            this.l.b -= var2;
            return new ado(this.l.b(), var2, this.l.k());
        }
    }

    @Override
    public ado b(int var1) {
        if (var1 == 0 && this.l != null) {
            ado var2 = this.l;
            this.l = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void a(int var1, ado var2) {
        if (var1 == 0) {
            this.l = var2;
        }
    }

    @Override
    public String b_() {
        return this.d() ? this.m : "container.beacon";
    }

    @Override
    public boolean d() {
        return this.m != null && this.m.length() > 0;
    }

    public void a(String var1) {
        this.m = var1;
    }

    @Override
    public int e() {
        return 1;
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
        return var2.b() == adp.bC || var2.b() == adp.i || var2.b() == adp.k || var2.b() == adp.j;
    }

    @Override
    public String m() {
        return "minecraft:beacon";
    }

    @Override
    public aac a(zf var1) {
        return new aah(var1, this);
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
        }
    }

    @Override
    public int i() {
        return 3;
    }
}

