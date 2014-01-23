import java.util.Random;

public class atp extends asr {
    private aju a;

    public atp(aju var1) {
        this.a = var1;
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        if (var1.c(var3.a()) != ajz.b) {
            return false;
        }

        if (var1.c(var3.b()) != ajz.b) {
            return false;
        }

        if (var1.c(var3).o() != ayc.a && var1.c(var3) != ajz.b) {
            return false;
        }

        int var4 = 0;
        if (var1.c(var3.e()) == ajz.b) {
            var4++;
        }

        if (var1.c(var3.f()) == ajz.b) {
            var4++;
        }

        if (var1.c(var3.c()) == ajz.b) {
            var4++;
        }

        if (var1.c(var3.d()) == ajz.b) {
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

        if (var4 == 3 && var5 == 1) {
            var1.d(var3, this.a, 0, 2);
            var1.a(this.a, var3, var2);
        }

        return true;
    }
}

