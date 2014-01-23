import java.util.Random;

public class ats extends asr {
    private aju a;
    private int b;

    public ats(aju var1, int var2) {
        this.a = var1;
        this.b = var2;
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        aju var4;
        while (((var4 = var1.c(var3)).o() == ayc.a || var4.o() == ayc.j) && var3.o() > 0) {
            var3 = var3.b();
        }

        for (int var5 = 0; var5 < 128; var5++) {
            cw var6 = var3.a(var2.nextInt(8) - var2.nextInt(8), var2.nextInt(4) - var2.nextInt(4), var2.nextInt(8) - var2.nextInt(8));
            if (var1.d(var6) && this.a.i(var1, var6)) {
                var1.d(var6, this.a, this.b, 2);
            }
        }

        return true;
    }
}

