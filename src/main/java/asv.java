import java.util.Random;

public class asv extends asr {
    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        if (!var1.d(var3)) {
            return false;
        }

        if (var1.c(var3.a()) != ajz.aL) {
            return false;
        }

        var1.d(var3, ajz.aN, 0, 2);

        for (int var4 = 0; var4 < 1500; var4++) {
            cw var5 = var3.a(var2.nextInt(8) - var2.nextInt(8), var2.nextInt(12), var2.nextInt(8) - var2.nextInt(8));
            if (var1.c(var5).o() == ayc.a) {
                int var6 = 0;

                for (de var10 : de.values()) {
                    if (var1.c(var5.a(var10)) == ajz.aN) {
                        var6++;
                    }

                    if (var6 > 1) {
                        break;
                    }
                }

                if (var6 == 1) {
                    var1.d(var5, ajz.aN, 0, 2);
                }
            }
        }

        return true;
    }
}

