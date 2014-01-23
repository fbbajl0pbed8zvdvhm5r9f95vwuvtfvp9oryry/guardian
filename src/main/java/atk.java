import java.util.Random;

public class atk extends asr {
    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        for (int var4 = 0; var4 < 20; var4++) {
            cw var5 = var3.a(var2.nextInt(4) - var2.nextInt(4), 0, var2.nextInt(4) - var2.nextInt(4));
            if (var1.d(var5)) {
                cw var6 = var5.b();
                if (var1.c(var6.e()).o() == ayc.h || var1.c(var6.f()).o() == ayc.h || var1.c(var6.c()).o() == ayc.h || var1.c(var6.d()).o() == ayc.h) {
                    int var7 = 2 + var2.nextInt(var2.nextInt(3) + 1);

                    for (int var8 = 0; var8 < var7; var8++) {
                        if (ajz.aH.i(var1, var5)) {
                            var1.d(var5.b(var8), ajz.aH, 0, 2);
                        }
                    }
                }
            }
        }

        return true;
    }
}

