import java.util.Random;

public class ask extends asr {
    private final qo[] a;
    private final int b;

    public ask(qo[] var1, int var2) {
        this.a = var1;
        this.b = var2;
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        aju var4;
        while (((var4 = var1.c(var3)).o() == ayc.a || var4.o() == ayc.j) && var3.o() > 1) {
            var3 = var3.b();
        }

        if (var3.o() < 1) {
            return false;
        }

        var3 = var3.a();

        for (int var5 = 0; var5 < 4; var5++) {
            cw var6 = var3.a(var2.nextInt(4) - var2.nextInt(4), var2.nextInt(3) - var2.nextInt(3), var2.nextInt(4) - var2.nextInt(4));
            if (var1.d(var6) && ahn.a(var1, var6.b())) {
                var1.d(var6, ajz.ae, 0, 2);
                apu var7 = (apu)var1.r(var6);
                cw var8 = var6.f();
                cw var9 = var6.e();
                cw var10 = var6.c();
                cw var11 = var6.d();
                if (var7 != null) {
                    qo.a(var2, this.a, var7, this.b);
                }

                if (var1.d(var9) && ahn.a(var1, var9.b())) {
                    var1.d(var9, ajz.aa, 0, 2);
                }

                if (var1.d(var8) && ahn.a(var1, var8.b())) {
                    var1.d(var8, ajz.aa, 0, 2);
                }

                if (var1.d(var10) && ahn.a(var1, var10.b())) {
                    var1.d(var10, ajz.aa, 0, 2);
                }

                if (var1.d(var11) && ahn.a(var1, var11.b())) {
                    var1.d(var11, ajz.aa, 0, 2);
                }

                return true;
            }
        }

        return false;
    }
}

