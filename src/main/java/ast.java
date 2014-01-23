import java.util.Random;

public class ast extends att {
    private int a;
    private int b;

    public ast(int var1, int var2) {
        super(false);
        this.b = var1;
        this.a = var2;
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        aju var4;
        while (((var4 = var1.c(var3)).o() == ayc.a || var4.o() == ayc.j) && var3.o() > 0) {
            var3 = var3.b();
        }

        aju var5 = var1.c(var3);
        if (var5 == ajz.d || var5 == ajz.c) {
            var3 = var3.a();
            this.a(var1, var3, ajz.r, this.b);

            for (int var6 = var3.o(); var6 <= var3.o() + 2; var6++) {
                int var7 = var6 - var3.o();
                int var8 = 2 - var7;

                for (int var9 = var3.n() - var8; var9 <= var3.n() + var8; var9++) {
                    int var10 = var9 - var3.n();

                    for (int var11 = var3.p() - var8; var11 <= var3.p() + var8; var11++) {
                        int var12 = var11 - var3.p();
                        if (Math.abs(var10) != var8 || Math.abs(var12) != var8 || var2.nextInt(2) != 0) {
                            cw var13 = new cw(var9, var6, var11);
                            if (!var1.c(var13).j()) {
                                this.a(var1, var13, ajz.t, this.a);
                            }
                        }
                    }
                }
            }
        }

        return true;
    }
}

