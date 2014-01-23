import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aok extends aju {
    protected aok() {
        super(ayc.y);
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
        this.a(true);
        this.a(ace.c);
        this.b(0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.L = var1.a("snow");
    }

    @Override
    public bbd a(ahn var1, cw var2) {
        int var3 = var1.g(var2) & 7;
        float var4 = 0.125F;
        return new bbd(var2.n() + this.B, var2.o() + this.C, var2.p() + this.D, var2.n() + this.E, var2.o() + var3 * var4, var2.p() + this.G);
    }

    @Override
    public boolean c() {
        return false;
    }

    @Override
    public boolean d() {
        return false;
    }

    @Override
    public void f() {
        this.b(0);
    }

    @Override
    public void a(ahw var1, cw var2) {
        this.b(var1.g(var2));
    }

    protected void b(int var1) {
        int var2 = var1 & 7;
        float var3 = 2 * (1 + var2) / 16.0F;
        this.a(0.0F, 0.0F, 0.0F, 1.0F, var3, 1.0F);
    }

    @Override
    public boolean b(ahn var1, cw var2) {
        aju var3 = var1.c(var2.b());
        if (var3 != ajz.aD && var3 != ajz.cj) {
            if (var3.o() == ayc.j) {
                return true;
            } else {
                return var3 == this && (var1.g(var2.b()) & 7) == 7 ? true : var3.c() && var3.J.c();
            }
        } else {
            return false;
        }
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        this.l(var1, var2);
    }

    private boolean l(ahn var1, cw var2) {
        if (!this.b(var1, var2)) {
            this.b(var1, var2, var1.g(var2), 0);
            var1.h(var2);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void a(ahn var1, zh var2, cw var3, int var4) {
        int var5 = var4 & 7;
        this.a(var1, var3, new ado(adp.ay, var5 + 1, 0));
        var1.h(var3);
        var2.a(pg.C[aju.b(this)], 1);
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return adp.ay;
    }

    @Override
    public int a(Random var1) {
        return 0;
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        if (var1.b(ahy.b, var2) > 11) {
            this.b(var1, var2, var1.g(var2), 0);
            var1.h(var2);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean a(ahw var1, cw var2, de var3) {
        return var3 == de.b ? true : super.a(var1, var2, var3);
    }
}

