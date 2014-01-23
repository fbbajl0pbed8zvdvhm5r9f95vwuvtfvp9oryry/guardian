import java.util.Random;

public class asw extends asr {
    private final aju a;
    private final boolean b;

    public asw(aju var1, boolean var2) {
        this.a = var1;
        this.b = var2;
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        if (var1.c(var3.a()) != ajz.aL) {
            return false;
        }

        if (var1.c(var3).o() != ayc.a && var1.c(var3) != ajz.aL) {
            return false;
        }

        int var4 = 0;
        if (var1.c(var3.e()) == ajz.aL) {
            var4++;
        }

        if (var1.c(var3.f()) == ajz.aL) {
            var4++;
        }

        if (var1.c(var3.c()) == ajz.aL) {
            var4++;
        }

        if (var1.c(var3.d()) == ajz.aL) {
            var4++;
        }

        if (var1.c(var3.b()) == ajz.aL) {
            var4++;
        }

        int var5 = 0;
        if (var1.d(var3.e())) {
            var5++;
        }

        if (var1.d(var3.f())) {
            var5++;
        }

        if (var1.d(var3.c())) {
            var5++;
        }

        if (var1.d(var3.d())) {
            var5++;
        }

        if (var1.d(var3.b())) {
            var5++;
        }

        if (!this.b && var4 == 4 && var5 == 1 || var4 == 5) {
            var1.d(var3, this.a, 0, 2);
            var1.a(this.a, var3, var2);
        }

        return true;
    }
}

