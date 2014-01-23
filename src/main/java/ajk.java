import java.util.Random;

public class ajk extends asr {
    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        for (int var4 = 0; var4 < 10; var4++) {
            int var5 = var3.n() + var2.nextInt(8) - var2.nextInt(8);
            int var6 = var3.o() + var2.nextInt(4) - var2.nextInt(4);
            int var7 = var3.p() + var2.nextInt(8) - var2.nextInt(8);
            if (var1.d(new cw(var5, var6, var7)) && ajz.bi.b(var1, new cw(var5, var6, var7))) {
                var1.d(new cw(var5, var6, var7), ajz.bi, 0, 2);
            }
        }

        return true;
    }
}

