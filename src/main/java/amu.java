import java.util.Random;

public class amu extends akd implements aka {
    protected amu() {
        float var1 = 0.2F;
        this.a(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, var1 * 2.0F, 0.5F + var1);
        this.a(true);
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        if (var3.nextInt(25) == 0) {
            byte var4 = 4;
            int var5 = 5;

            for (int var6 = -var4; var6 <= var4; var6++) {
                for (int var7 = -var4; var7 <= var4; var7++) {
                    for (int var8 = -1; var8 <= 1; var8++) {
                        if (var1.c(var2.a(var6, var8, var7)) == this && --var5 <= 0) {
                            return;
                        }
                    }
                }
            }

            cw var9 = var2.a(var3.nextInt(3) - 1, var3.nextInt(2) - var3.nextInt(2), var3.nextInt(3) - 1);

            for (int var10 = 0; var10 < 4; var10++) {
                if (var1.d(var9) && this.i(var1, var9)) {
                    var2 = var9;
                }

                var9 = var2.a(var3.nextInt(3) - 1, var3.nextInt(2) - var3.nextInt(2), var3.nextInt(3) - 1);
            }

            if (var1.d(var9) && this.i(var1, var9)) {
                var1.d(var9, this, 0, 2);
            }
        }
    }

    @Override
    public boolean b(ahn var1, cw var2) {
        return super.b(var1, var2) && this.i(var1, var2);
    }

    @Override
    protected boolean a(aju var1) {
        return var1.j();
    }

    @Override
    public boolean i(ahn var1, cw var2) {
        if (var2.o() >= 0 && var2.o() < 256) {
            aju var3 = var1.c(var2.b());
            return var3 == ajz.bh || var3 == ajz.d && var1.g(var2.b()) == 2 || var1.k(var2) < 13 && this.a(var3);
        } else {
            return false;
        }
    }

    public boolean c(ahn var1, cw var2, Random var3) {
        int var4 = var1.g(var2);
        var1.h(var2);
        asx var5 = null;
        if (this == ajz.P) {
            var5 = new asx(0);
        } else if (this == ajz.Q) {
            var5 = new asx(1);
        }

        if (var5 != null && var5.a(var1, var3, var2)) {
            return true;
        }

        var1.d(var2, this, var4, 3);
        return false;
    }

    @Override
    public boolean a(ahn var1, cw var2, boolean var3) {
        return true;
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        return var2.nextFloat() < 0.4;
    }

    @Override
    public void b(ahn var1, Random var2, cw var3) {
        this.c(var1, var3, var2);
    }
}

