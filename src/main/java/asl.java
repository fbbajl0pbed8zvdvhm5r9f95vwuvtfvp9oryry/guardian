import java.util.Random;

public class asl extends asr {
    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        for (int var4 = 0; var4 < 10; var4++) {
            cw var5 = var3.a(var2.nextInt(8) - var2.nextInt(8), var2.nextInt(4) - var2.nextInt(4), var2.nextInt(8) - var2.nextInt(8));
            if (var1.d(var5)) {
                int var6 = 1 + var2.nextInt(var2.nextInt(3) + 1);

                for (int var7 = 0; var7 < var6; var7++) {
                    if (ajz.aF.i(var1, var5)) {
                        var1.d(var5.b(var7), ajz.aF, 0, 2);
                    }
                }
            }
        }

        return true;
    }
}

