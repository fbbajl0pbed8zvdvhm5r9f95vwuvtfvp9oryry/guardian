import java.util.Random;

public class asp extends asr {
    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        while (var1.d(var3) && var3.o() > 2) {
            var3 = var3.b();
        }

        if (var1.c(var3) != ajz.m) {
            return false;
        }

        for (int var4 = -2; var4 <= 2; var4++) {
            for (int var5 = -2; var5 <= 2; var5++) {
                if (var1.d(var3.a(var4, -1, var5)) && var1.d(var3.a(var4, -2, var5))) {
                    return false;
                }
            }
        }

        for (int var7 = -1; var7 <= 0; var7++) {
            for (int var11 = -2; var11 <= 2; var11++) {
                for (int var6 = -2; var6 <= 2; var6++) {
                    var1.d(var3.a(var11, var7, var6), ajz.A, 0, 2);
                }
            }
        }

        var1.d(var3, ajz.i, 0, 2);
        var1.d(var3.e(), ajz.i, 0, 2);
        var1.d(var3.f(), ajz.i, 0, 2);
        var1.d(var3.c(), ajz.i, 0, 2);
        var1.d(var3.d(), ajz.i, 0, 2);

        for (int var8 = -2; var8 <= 2; var8++) {
            for (int var12 = -2; var12 <= 2; var12++) {
                if (var8 == -2 || var8 == 2 || var12 == -2 || var12 == 2) {
                    var1.d(var3.a(var8, 1, var12), ajz.A, 0, 2);
                }
            }
        }

        var1.d(var3.a(2, 1, 0), ajz.U, 1, 2);
        var1.d(var3.a(-2, 1, 0), ajz.U, 1, 2);
        var1.d(var3.a(0, 1, 2), ajz.U, 1, 2);
        var1.d(var3.a(0, 1, -2), ajz.U, 1, 2);

        for (int var9 = -1; var9 <= 1; var9++) {
            for (int var13 = -1; var13 <= 1; var13++) {
                if (var9 == 0 && var13 == 0) {
                    var1.d(var3.a(var9, 4, var13), ajz.A, 0, 2);
                } else {
                    var1.d(var3.a(var9, 4, var13), ajz.U, 1, 2);
                }
            }
        }

        for (int var10 = 1; var10 <= 3; var10++) {
            var1.d(var3.a(-1, var10, -1), ajz.A, 0, 2);
            var1.d(var3.a(-1, var10, 1), ajz.A, 0, 2);
            var1.d(var3.a(1, var10, -1), ajz.A, 0, 2);
            var1.d(var3.a(1, var10, 1), ajz.A, 0, 2);
        }

        return true;
    }
}

