import java.util.Random;

public class alo extends aju {
    public static boolean M;

    public alo() {
        super(ayc.p);
        this.a(ace.b);
    }

    public alo(ayc var1) {
        super(var1);
    }

    @Override
    public void b_(ahn var1, cw var2) {
        var1.a(var2, this, this.a(var1));
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        var1.a(var2, this, this.a(var1));
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        if (!var1.C) {
            this.m(var1, var2);
        }
    }

    private void m(ahn var1, cw var2) {
        if (l(var1, var2.b()) && var2.o() >= 0) {
            byte var3 = 32;
            if (M || !var1.a(var2.a(-var3, -var3, -var3), var2.a(var3, var3, var3))) {
                var1.h(var2);
                cw var5 = var2.b();

                while (l(var1, var5) && var5.o() > 0) {
                    var5 = var5.b();
                }

                if (var5.o() > 0) {
                    var1.b(var5, this);
                }
            } else if (!var1.C) {
                xi var4 = new xi(var1, var2.n() + 0.5F, var2.o() + 0.5F, var2.p() + 0.5F, this, var1.g(var2));
                this.a(var4);
                var1.d(var4);
            }
        }
    }

    protected void a(xi var1) {
    }

    @Override
    public int a(ahn var1) {
        return 2;
    }

    public static boolean l(ahn var0, cw var1) {
        aju var2 = var0.c(var1);
        ayc var3 = var2.J;
        return var2 == ajz.ab || var3 == ayc.a || var3 == ayc.h || var3 == ayc.i;
    }

    public void a(ahn var1, cw var2, int var3) {
    }
}

