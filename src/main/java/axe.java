import java.util.List;
import java.util.Random;

public class axe extends axm {
    public axe() {
    }

    public axe(axj var1, int var2, Random var3, atz var4, de var5) {
        super(var1, var2);
        this.g = var5;
        this.f = var4;
    }

    public static axe a(axj var0, List var1, Random var2, int var3, int var4, int var5, de var6, int var7) {
        atz var8 = atz.a(var3, var4, var5, 0, 0, 0, 9, 7, 11, var6);
        return a(var8) && awr.a(var1, var8) == null ? new axe(var0, var7, var2, var8, var6) : null;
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
        this.a(var1, var3, 2, 0, 6, 8, 0, 10, ajz.d, ajz.d, false);
        this.a(var1, ajz.e, 0, 6, 0, 6, var3);
        this.a(var1, var3, 2, 1, 6, 2, 1, 10, ajz.aJ, ajz.aJ, false);
        this.a(var1, var3, 8, 1, 6, 8, 1, 10, ajz.aJ, ajz.aJ, false);
        this.a(var1, var3, 3, 1, 10, 7, 1, 10, ajz.aJ, ajz.aJ, false);
        this.a(var1, var3, 1, 0, 1, 7, 0, 4, ajz.f, ajz.f, false);
        this.a(var1, var3, 0, 0, 0, 0, 3, 5, ajz.e, ajz.e, false);
        this.a(var1, var3, 8, 0, 0, 8, 3, 5, ajz.e, ajz.e, false);
        this.a(var1, var3, 1, 0, 0, 7, 1, 0, ajz.e, ajz.e, false);
        this.a(var1, var3, 1, 0, 5, 7, 1, 5, ajz.e, ajz.e, false);
        this.a(var1, var3, 1, 2, 0, 7, 3, 0, ajz.f, ajz.f, false);
        this.a(var1, var3, 1, 2, 5, 7, 3, 5, ajz.f, ajz.f, false);
        this.a(var1, var3, 0, 4, 1, 8, 4, 1, ajz.f, ajz.f, false);
        this.a(var1, var3, 0, 4, 4, 8, 4, 4, ajz.f, ajz.f, false);
        this.a(var1, var3, 0, 5, 2, 8, 5, 3, ajz.f, ajz.f, false);
        this.a(var1, ajz.f, 0, 0, 4, 2, var3);
        this.a(var1, ajz.f, 0, 0, 4, 3, var3);
        this.a(var1, ajz.f, 0, 8, 4, 2, var3);
        this.a(var1, ajz.f, 0, 8, 4, 3, var3);
        int var4 = this.a(ajz.ad, 3);
        int var5 = this.a(ajz.ad, 2);

        for (int var6 = -1; var6 <= 2; var6++) {
            for (int var7 = 0; var7 <= 8; var7++) {
                this.a(var1, ajz.ad, var4, var7, 4 + var6, var6, var3);
                this.a(var1, ajz.ad, var5, var7, 4 + var6, 5 - var6, var3);
            }
        }

        this.a(var1, ajz.r, 0, 0, 2, 1, var3);
        this.a(var1, ajz.r, 0, 0, 2, 4, var3);
        this.a(var1, ajz.r, 0, 8, 2, 1, var3);
        this.a(var1, ajz.r, 0, 8, 2, 4, var3);
        this.a(var1, ajz.aZ, 0, 0, 2, 2, var3);
        this.a(var1, ajz.aZ, 0, 0, 2, 3, var3);
        this.a(var1, ajz.aZ, 0, 8, 2, 2, var3);
        this.a(var1, ajz.aZ, 0, 8, 2, 3, var3);
        this.a(var1, ajz.aZ, 0, 2, 2, 5, var3);
        this.a(var1, ajz.aZ, 0, 3, 2, 5, var3);
        this.a(var1, ajz.aZ, 0, 5, 2, 0, var3);
        this.a(var1, ajz.aZ, 0, 6, 2, 5, var3);
        this.a(var1, ajz.aJ, 0, 2, 1, 3, var3);
        this.a(var1, ajz.aw, 0, 2, 2, 3, var3);
        this.a(var1, ajz.f, 0, 1, 1, 4, var3);
        this.a(var1, ajz.ad, this.a(ajz.ad, 3), 2, 1, 4, var3);
        this.a(var1, ajz.ad, this.a(ajz.ad, 1), 1, 1, 3, var3);
        this.a(var1, var3, 5, 0, 1, 7, 0, 3, ajz.T, ajz.T, false);
        this.a(var1, ajz.T, 0, 6, 1, 1, var3);
        this.a(var1, ajz.T, 0, 6, 1, 2, var3);
        this.a(var1, ajz.a, 0, 2, 1, 0, var3);
        this.a(var1, ajz.a, 0, 2, 2, 0, var3);
        this.a(var1, ajz.aa, 0, 2, 3, 1, var3);
        this.a(var1, var3, var2, 2, 1, 0, de.b(this.a(ajz.ao, 1)));
        if (this.a(var1, 2, 0, -1, var3).o() == ayc.a && this.a(var1, 2, -1, -1, var3).o() != ayc.a) {
            this.a(var1, ajz.ar, this.a(ajz.ar, 3), 2, 0, -1, var3);
        }

        this.a(var1, ajz.a, 0, 6, 1, 5, var3);
        this.a(var1, ajz.a, 0, 6, 2, 5, var3);
        this.a(var1, ajz.aa, 0, 6, 3, 4, var3);
        this.a(var1, var3, var2, 6, 1, 5, de.b(this.a(ajz.ao, 1)));

        for (int var8 = 0; var8 < 5; var8++) {
            for (int var9 = 0; var9 < 9; var9++) {
                this.b(var1, var9, 7, var8, var3);
                this.b(var1, ajz.e, 0, var9, -1, var8, var3);
            }
        }

        this.a(var1, var3, 4, 1, 2, 2);
        return true;
    }

    @Override
    protected int c(int var1, int var2) {
        return var1 == 0 ? 4 : super.c(var1, var2);
    }
}

