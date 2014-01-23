import java.util.List;
import java.util.Random;

public class awz extends axm {
    public awz() {
    }

    public awz(axj var1, int var2, Random var3, atz var4, de var5) {
        super(var1, var2);
        this.g = var5;
        this.f = var4;
    }

    public static awz a(axj var0, List var1, Random var2, int var3, int var4, int var5, de var6, int var7) {
        atz var8 = atz.a(var3, var4, var5, 0, 0, 0, 9, 9, 6, var6);
        return a(var8) && awr.a(var1, var8) == null ? new awz(var0, var7, var2, var8, var6) : null;
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        if (this.k < 0) {
            this.k = this.b(var1, var3);
            if (this.k < 0) {
                return true;
            }

            this.f.a(0, this.k - this.f.e + 9 - 1, 0);
        }

        this.a(var1, var3, 1, 1, 1, 7, 5, 4, ajz.a, ajz.a, false);
        this.a(var1, var3, 0, 0, 0, 8, 0, 5, ajz.e, ajz.e, false);
        this.a(var1, var3, 0, 5, 0, 8, 5, 5, ajz.e, ajz.e, false);
        this.a(var1, var3, 0, 6, 1, 8, 6, 4, ajz.e, ajz.e, false);
        this.a(var1, var3, 0, 7, 2, 8, 7, 3, ajz.e, ajz.e, false);
        int var4 = this.a(ajz.ad, 3);
        int var5 = this.a(ajz.ad, 2);

        for (int var6 = -1; var6 <= 2; var6++) {
            for (int var7 = 0; var7 <= 8; var7++) {
                this.a(var1, ajz.ad, var4, var7, 6 + var6, var6, var3);
                this.a(var1, ajz.ad, var5, var7, 6 + var6, 5 - var6, var3);
            }
        }

        this.a(var1, var3, 0, 1, 0, 0, 1, 5, ajz.e, ajz.e, false);
        this.a(var1, var3, 1, 1, 5, 8, 1, 5, ajz.e, ajz.e, false);
        this.a(var1, var3, 8, 1, 0, 8, 1, 4, ajz.e, ajz.e, false);
        this.a(var1, var3, 2, 1, 0, 7, 1, 0, ajz.e, ajz.e, false);
        this.a(var1, var3, 0, 2, 0, 0, 4, 0, ajz.e, ajz.e, false);
        this.a(var1, var3, 0, 2, 5, 0, 4, 5, ajz.e, ajz.e, false);
        this.a(var1, var3, 8, 2, 5, 8, 4, 5, ajz.e, ajz.e, false);
        this.a(var1, var3, 8, 2, 0, 8, 4, 0, ajz.e, ajz.e, false);
        this.a(var1, var3, 0, 2, 1, 0, 4, 4, ajz.f, ajz.f, false);
        this.a(var1, var3, 1, 2, 5, 7, 4, 5, ajz.f, ajz.f, false);
        this.a(var1, var3, 8, 2, 1, 8, 4, 4, ajz.f, ajz.f, false);
        this.a(var1, var3, 1, 2, 0, 7, 4, 0, ajz.f, ajz.f, false);
        this.a(var1, ajz.aZ, 0, 4, 2, 0, var3);
        this.a(var1, ajz.aZ, 0, 5, 2, 0, var3);
        this.a(var1, ajz.aZ, 0, 6, 2, 0, var3);
        this.a(var1, ajz.aZ, 0, 4, 3, 0, var3);
        this.a(var1, ajz.aZ, 0, 5, 3, 0, var3);
        this.a(var1, ajz.aZ, 0, 6, 3, 0, var3);
        this.a(var1, ajz.aZ, 0, 0, 2, 2, var3);
        this.a(var1, ajz.aZ, 0, 0, 2, 3, var3);
        this.a(var1, ajz.aZ, 0, 0, 3, 2, var3);
        this.a(var1, ajz.aZ, 0, 0, 3, 3, var3);
        this.a(var1, ajz.aZ, 0, 8, 2, 2, var3);
        this.a(var1, ajz.aZ, 0, 8, 2, 3, var3);
        this.a(var1, ajz.aZ, 0, 8, 3, 2, var3);
        this.a(var1, ajz.aZ, 0, 8, 3, 3, var3);
        this.a(var1, ajz.aZ, 0, 2, 2, 5, var3);
        this.a(var1, ajz.aZ, 0, 3, 2, 5, var3);
        this.a(var1, ajz.aZ, 0, 5, 2, 5, var3);
        this.a(var1, ajz.aZ, 0, 6, 2, 5, var3);
        this.a(var1, var3, 1, 4, 1, 7, 4, 1, ajz.f, ajz.f, false);
        this.a(var1, var3, 1, 4, 4, 7, 4, 4, ajz.f, ajz.f, false);
        this.a(var1, var3, 1, 3, 4, 7, 3, 4, ajz.X, ajz.X, false);
        this.a(var1, ajz.f, 0, 7, 1, 4, var3);
        this.a(var1, ajz.ad, this.a(ajz.ad, 0), 7, 1, 3, var3);
        int var9 = this.a(ajz.ad, 3);
        this.a(var1, ajz.ad, var9, 6, 1, 4, var3);
        this.a(var1, ajz.ad, var9, 5, 1, 4, var3);
        this.a(var1, ajz.ad, var9, 4, 1, 4, var3);
        this.a(var1, ajz.ad, var9, 3, 1, 4, var3);
        this.a(var1, ajz.aJ, 0, 6, 1, 3, var3);
        this.a(var1, ajz.aw, 0, 6, 2, 3, var3);
        this.a(var1, ajz.aJ, 0, 4, 1, 3, var3);
        this.a(var1, ajz.aw, 0, 4, 2, 3, var3);
        this.a(var1, ajz.ai, 0, 7, 1, 1, var3);
        this.a(var1, ajz.a, 0, 1, 1, 0, var3);
        this.a(var1, ajz.a, 0, 1, 2, 0, var3);
        this.a(var1, var3, var2, 1, 1, 0, de.b(this.a(ajz.ao, 1)));
        if (this.a(var1, 1, 0, -1, var3).o() == ayc.a && this.a(var1, 1, -1, -1, var3).o() != ayc.a) {
            this.a(var1, ajz.ar, this.a(ajz.ar, 3), 1, 0, -1, var3);
        }

        for (int var10 = 0; var10 < 6; var10++) {
            for (int var8 = 0; var8 < 9; var8++) {
                this.b(var1, var8, 9, var10, var3);
                this.b(var1, ajz.e, 0, var8, -1, var10, var3);
            }
        }

        this.a(var1, var3, 2, 1, 2, 1);
        return true;
    }

    @Override
    protected int c(int var1, int var2) {
        return 1;
    }
}

