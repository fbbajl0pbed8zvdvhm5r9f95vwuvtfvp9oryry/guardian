import java.util.List;
import java.util.Random;

public class axl extends axm {
    public axl() {
    }

    public axl(axj var1, int var2, Random var3, atz var4, de var5) {
        super(var1, var2);
        this.g = var5;
        this.f = var4;
    }

    public static axl a(axj var0, List var1, Random var2, int var3, int var4, int var5, de var6, int var7) {
        atz var8 = atz.a(var3, var4, var5, 0, 0, 0, 9, 7, 12, var6);
        return a(var8) && awr.a(var1, var8) == null ? new axl(var0, var7, var2, var8, var6) : null;
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        if (this.k < 0) {
            this.k = this.b(var1, var3);
            if (this.k < 0) {
                return true;
            }

            this.f.a(0, this.k - this.f.e + 7 - 1, 0);
        }

        this.a(var1, var3, 1, 1, 1, 7, 4, 4, ajz.a, ajz.a, false);
        this.a(var1, var3, 2, 1, 6, 8, 4, 10, ajz.a, ajz.a, false);
        this.a(var1, var3, 2, 0, 5, 8, 0, 10, ajz.f, ajz.f, false);
        this.a(var1, var3, 1, 0, 1, 7, 0, 4, ajz.f, ajz.f, false);
        this.a(var1, var3, 0, 0, 0, 0, 3, 5, ajz.e, ajz.e, false);
        this.a(var1, var3, 8, 0, 0, 8, 3, 10, ajz.e, ajz.e, false);
        this.a(var1, var3, 1, 0, 0, 7, 2, 0, ajz.e, ajz.e, false);
        this.a(var1, var3, 1, 0, 5, 2, 1, 5, ajz.e, ajz.e, false);
        this.a(var1, var3, 2, 0, 6, 2, 3, 10, ajz.e, ajz.e, false);
        this.a(var1, var3, 3, 0, 10, 7, 3, 10, ajz.e, ajz.e, false);
        this.a(var1, var3, 1, 2, 0, 7, 3, 0, ajz.f, ajz.f, false);
        this.a(var1, var3, 1, 2, 5, 2, 3, 5, ajz.f, ajz.f, false);
        this.a(var1, var3, 0, 4, 1, 8, 4, 1, ajz.f, ajz.f, false);
        this.a(var1, var3, 0, 4, 4, 3, 4, 4, ajz.f, ajz.f, false);
        this.a(var1, var3, 0, 5, 2, 8, 5, 3, ajz.f, ajz.f, false);
        this.a(var1, ajz.f, 0, 0, 4, 2, var3);
        this.a(var1, ajz.f, 0, 0, 4, 3, var3);
        this.a(var1, ajz.f, 0, 8, 4, 2, var3);
        this.a(var1, ajz.f, 0, 8, 4, 3, var3);
        this.a(var1, ajz.f, 0, 8, 4, 4, var3);
        int var4 = this.a(ajz.ad, 3);
        int var5 = this.a(ajz.ad, 2);

        for (int var6 = -1; var6 <= 2; var6++) {
            for (int var7 = 0; var7 <= 8; var7++) {
                this.a(var1, ajz.ad, var4, var7, 4 + var6, var6, var3);
                if ((var6 > -1 || var7 <= 1) && (var6 > 0 || var7 <= 3) && (var6 > 1 || var7 <= 4 || var7 >= 6)) {
                    this.a(var1, ajz.ad, var5, var7, 4 + var6, 5 - var6, var3);
                }
            }
        }

        this.a(var1, var3, 3, 4, 5, 3, 4, 10, ajz.f, ajz.f, false);
        this.a(var1, var3, 7, 4, 2, 7, 4, 10, ajz.f, ajz.f, false);
        this.a(var1, var3, 4, 5, 4, 4, 5, 10, ajz.f, ajz.f, false);
        this.a(var1, var3, 6, 5, 4, 6, 5, 10, ajz.f, ajz.f, false);
        this.a(var1, var3, 5, 6, 3, 5, 6, 10, ajz.f, ajz.f, false);
        int var10 = this.a(ajz.ad, 0);

        for (int var11 = 4; var11 >= 1; var11--) {
            this.a(var1, ajz.f, 0, var11, 2 + var11, 7 - var11, var3);

            for (int var8 = 8 - var11; var8 <= 10; var8++) {
                this.a(var1, ajz.ad, var10, var11, 2 + var11, var8, var3);
            }
        }

        int var12 = this.a(ajz.ad, 1);
        this.a(var1, ajz.f, 0, 6, 6, 3, var3);
        this.a(var1, ajz.f, 0, 7, 5, 4, var3);
        this.a(var1, ajz.ad, var12, 6, 6, 4, var3);

        for (int var13 = 6; var13 <= 8; var13++) {
            for (int var9 = 5; var9 <= 10; var9++) {
                this.a(var1, ajz.ad, var12, var13, 12 - var13, var9, var3);
            }
        }

        this.a(var1, ajz.r, 0, 0, 2, 1, var3);
        this.a(var1, ajz.r, 0, 0, 2, 4, var3);
        this.a(var1, ajz.aZ, 0, 0, 2, 2, var3);
        this.a(var1, ajz.aZ, 0, 0, 2, 3, var3);
        this.a(var1, ajz.r, 0, 4, 2, 0, var3);
        this.a(var1, ajz.aZ, 0, 5, 2, 0, var3);
        this.a(var1, ajz.r, 0, 6, 2, 0, var3);
        this.a(var1, ajz.r, 0, 8, 2, 1, var3);
        this.a(var1, ajz.aZ, 0, 8, 2, 2, var3);
        this.a(var1, ajz.aZ, 0, 8, 2, 3, var3);
        this.a(var1, ajz.r, 0, 8, 2, 4, var3);
        this.a(var1, ajz.f, 0, 8, 2, 5, var3);
        this.a(var1, ajz.r, 0, 8, 2, 6, var3);
        this.a(var1, ajz.aZ, 0, 8, 2, 7, var3);
        this.a(var1, ajz.aZ, 0, 8, 2, 8, var3);
        this.a(var1, ajz.r, 0, 8, 2, 9, var3);
        this.a(var1, ajz.r, 0, 2, 2, 6, var3);
        this.a(var1, ajz.aZ, 0, 2, 2, 7, var3);
        this.a(var1, ajz.aZ, 0, 2, 2, 8, var3);
        this.a(var1, ajz.r, 0, 2, 2, 9, var3);
        this.a(var1, ajz.r, 0, 4, 4, 10, var3);
        this.a(var1, ajz.aZ, 0, 5, 4, 10, var3);
        this.a(var1, ajz.r, 0, 6, 4, 10, var3);
        this.a(var1, ajz.f, 0, 5, 5, 10, var3);
        this.a(var1, ajz.a, 0, 2, 1, 0, var3);
        this.a(var1, ajz.a, 0, 2, 2, 0, var3);
        this.a(var1, ajz.aa, 0, 2, 3, 1, var3);
        this.a(var1, var3, var2, 2, 1, 0, de.b(this.a(ajz.ao, 1)));
        this.a(var1, var3, 1, 0, -1, 3, 2, -1, ajz.a, ajz.a, false);
        if (this.a(var1, 2, 0, -1, var3).o() == ayc.a && this.a(var1, 2, -1, -1, var3).o() != ayc.a) {
            this.a(var1, ajz.ar, this.a(ajz.ar, 3), 2, 0, -1, var3);
        }

        for (int var14 = 0; var14 < 5; var14++) {
            for (int var16 = 0; var16 < 9; var16++) {
                this.b(var1, var16, 7, var14, var3);
                this.b(var1, ajz.e, 0, var16, -1, var14, var3);
            }
        }

        for (int var15 = 5; var15 < 11; var15++) {
            for (int var17 = 2; var17 < 9; var17++) {
                this.b(var1, var17, 7, var15, var3);
                this.b(var1, ajz.e, 0, var17, -1, var15, var3);
            }
        }

        this.a(var1, var3, 4, 1, 2, 2);
        return true;
    }
}

