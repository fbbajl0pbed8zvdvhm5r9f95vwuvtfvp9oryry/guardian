import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class sq extends so {
    public sq(ahn var1) {
        super(var1);
    }

    public sq(ahn var1, int var2, int var3, int var4) {
        super(var1, var2, var3, var4);
        this.b(var2 + 0.5, var3 + 0.5, var4 + 0.5);
    }

    @Override
    protected void c() {
        super.c();
    }

    @Override
    public void a(de var1) {
    }

    @Override
    public int f() {
        return 9;
    }

    @Override
    public int g() {
        return 9;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean a(double var1) {
        return var1 < 1024.0;
    }

    @Override
    public void b(ru var1) {
    }

    @Override
    public boolean d(ea var1) {
        return false;
    }

    @Override
    public void b(ea var1) {
    }

    @Override
    public void a(ea var1) {
    }

    @Override
    public boolean c(zh var1) {
        ado var2 = var1.bh();
        boolean var3 = false;
        if (var2 != null && var2.b() == adp.ca && !this.o.C) {
            double var4 = 7.0;
            List var6 = this.o.a(ss.class, new bbd(this.s - var4, this.t - var4, this.u - var4, this.s + var4, this.t + var4, this.u + var4));
            if (var6 != null) {
                for (ss var8 : var6) {
                    if (var8.bO() && var8.bP() == var1) {
                        var8.a(this, true);
                        var3 = true;
                    }
                }
            }
        }

        if (!this.o.C && !var3) {
            this.E();
            if (var1.bE.d) {
                double var9 = 7.0;
                List var10 = this.o.a(ss.class, new bbd(this.s - var9, this.t - var9, this.u - var9, this.s + var9, this.t + var9, this.u + var9));
                if (var10 != null) {
                    for (ss var12 : var10) {
                        if (var12.bO() && var12.bP() == this) {
                            var12.a(true, false);
                        }
                    }
                }
            }
        }

        return true;
    }

    @Override
    public boolean e() {
        return this.o.c(new cw(this.b, this.c, this.d)).b() == 11;
    }

    public static sq a(ahn var0, int var1, int var2, int var3) {
        sq var4 = new sq(var0, var1, var2, var3);
        var4.n = true;
        var0.d(var4);
        return var4;
    }

    public static sq b(ahn var0, int var1, int var2, int var3) {
        List var4 = var0.a(sq.class, new bbd(var1 - 1.0, var2 - 1.0, var3 - 1.0, var1 + 1.0, var2 + 1.0, var3 + 1.0));
        if (var4 != null) {
            for (sq var6 : var4) {
                if (var6.b == var1 && var6.c == var2 && var6.d == var3) {
                    return var6;
                }
            }
        }

        return null;
    }
}

