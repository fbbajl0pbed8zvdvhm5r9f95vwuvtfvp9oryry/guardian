import java.util.Random;

public class aso extends asr {
    private aju a;

    public aso(aju var1) {
        this.a = var1;
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        aju var4;
        while (((var4 = var1.c(var3)).o() == ayc.a || var4.o() == ayc.j) && var3.o() > 0) {
            var3 = var3.b();
        }

        for (int var5 = 0; var5 < 4; var5++) {
            cw var6 = new cw(var2.nextInt(8) - var2.nextInt(8), var2.nextInt(4) - var2.nextInt(4), var2.nextInt(8) - var2.nextInt(8));
            if (var1.d(var6) && this.a.i(var1, var6)) {
                var1.d(var6, this.a, 0, 2);
            }
        }

        return true;
    }
}

