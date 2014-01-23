import java.util.Random;

public class ass extends asr {
    private aju a;
    private int b;

    public ass(aju var1) {
        this.a = var1;
    }

    public void a(aju var1, int var2) {
        this.a = var1;
        this.b = var2;
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        for (int var4 = 0; var4 < 64; var4++) {
            cw var5 = var3.a(var2.nextInt(8) - var2.nextInt(8), var2.nextInt(4) - var2.nextInt(4), var2.nextInt(8) - var2.nextInt(8));
            if (var1.d(var5) && (!var1.s.p() || var5.o() < 255) && this.a.i(var1, var5)) {
                var1.d(var5, this.a, this.b, 2);
            }
        }

        return true;
    }
}

