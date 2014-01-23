import java.util.Random;

public class atc extends ate {
    public atc(boolean var1, int var2, int var3, int var4, int var5) {
        super(var1, var2, var3, var4, var5);
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        int var4 = this.a(var2);
        if (!this.a(var1, var2, var3, var4)) {
            return false;
        }

        this.c(var1, var3.b(var4), 2);

        for (int var5 = var3.o() + var4 - 2 - var2.nextInt(4); var5 > var3.o() + var4 / 2; var5 -= 2 + var2.nextInt(4)) {
            float var6 = var2.nextFloat() * (float) Math.PI * 2.0F;
            int var7 = var3.n() + (int)(0.5F + py.b(var6) * 4.0F);
            int var8 = var3.p() + (int)(0.5F + py.a(var6) * 4.0F);

            for (int var9 = 0; var9 < 5; var9++) {
                var7 = var3.n() + (int)(1.5F + py.b(var6) * var9);
                var8 = var3.p() + (int)(1.5F + py.a(var6) * var9);
                this.a(var1, new cw(var7, var5 - 3 + var9 / 2, var8), ajz.r, this.b);
            }

            int var16 = 1 + var2.nextInt(2);
            int var10 = var5;

            for (int var11 = var10 - var16; var11 <= var10; var11++) {
                int var12 = var11 - var10;
                this.b(var1, new cw(var7, var11, var8), 1 - var12);
            }
        }

        for (int var13 = 0; var13 < var4; var13++) {
            cw var14 = var3.b(var13);
            if (this.a(var1.c(var14).o())) {
                this.a(var1, var14, ajz.r, this.b);
                if (var13 > 0) {
                    this.b(var1, var2, var14.e(), ape.M);
                    this.b(var1, var2, var14.c(), ape.a);
                }
            }

            if (var13 < var4 - 1) {
                cw var15 = var14.f();
                if (this.a(var1.c(var15).o())) {
                    this.a(var1, var15, ajz.r, this.b);
                    if (var13 > 0) {
                        this.b(var1, var2, var15.f(), ape.N);
                        this.b(var1, var2, var15.c(), ape.a);
                    }
                }

                cw var17 = var14.d().f();
                if (this.a(var1.c(var17).o())) {
                    this.a(var1, var17, ajz.r, this.b);
                    if (var13 > 0) {
                        this.b(var1, var2, var17.f(), ape.N);
                        this.b(var1, var2, var17.d(), ape.b);
                    }
                }

                cw var18 = var14.d();
                if (this.a(var1.c(var18).o())) {
                    this.a(var1, var18, ajz.r, this.b);
                    if (var13 > 0) {
                        this.b(var1, var2, var18.e(), ape.M);
                        this.b(var1, var2, var18.d(), ape.b);
                    }
                }
            }
        }

        return true;
    }

    private boolean a(ayc var1) {
        return var1 == ayc.a || var1 == ayc.j;
    }

    private void b(ahn var1, Random var2, cw var3, int var4) {
        if (var2.nextInt(3) > 0 && var1.d(var3)) {
            this.a(var1, var3, ajz.bd, var4);
        }
    }

    private void c(ahn var1, cw var2, int var3) {
        byte var4 = 2;

        for (int var5 = -var4; var5 <= 0; var5++) {
            this.a(var1, var2.b(var5), var3 + 1 - var5);
        }
    }
}

