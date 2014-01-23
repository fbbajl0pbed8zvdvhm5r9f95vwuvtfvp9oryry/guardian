import java.util.Random;

public class asq extends asr {
    private int a;

    public void a(int var1) {
        this.a = var1;
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        boolean var4 = false;

        for (int var5 = 0; var5 < 64; var5++) {
            cw var6 = new cw(var2.nextInt(8) - var2.nextInt(8), var2.nextInt(4) - var2.nextInt(4), var2.nextInt(8) - var2.nextInt(8));
            if (var1.d(var6) && (!var1.s.p() || var6.o() < 254) && ajz.cn.b(var1, var6)) {
                ajz.cn.c(var1, var6, this.a, 2);
                var4 = true;
            }
        }

        return var4;
    }
}

