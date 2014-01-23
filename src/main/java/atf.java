import java.util.Random;

public class atf extends asr {
    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        for (int var4 = 0; var4 < 64; var4++) {
            cw var5 = var3.a(var2.nextInt(8) - var2.nextInt(8), var2.nextInt(4) - var2.nextInt(4), var2.nextInt(8) - var2.nextInt(8));
            if (ajz.ba.b(var1, var5) && var1.c(var5.b()) == ajz.c) {
                var1.d(var5, ajz.ba, 0, 2);
            }
        }

        return true;
    }
}

