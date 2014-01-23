import java.util.List;
import java.util.Random;

public class axh extends axm {
    public axh() {
    }

    public axh(axj var1, int var2, Random var3, atz var4, de var5) {
        super(var1, var2);
        this.g = var5;
        this.f = var4;
    }

    public static axh a(axj var0, List var1, Random var2, int var3, int var4, int var5, de var6, int var7) {
        atz var8 = atz.a(var3, var4, var5, 0, 0, 0, 5, 12, 9, var6);
        return a(var8) && awr.a(var1, var8) == null ? new axh(var0, var7, var2, var8, var6) : null;
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        if (this.k < 0) {
            this.k = this.b(var1, var3);
            if (this.k < 0) {
                return true;
            }

            this.f.a(0, this.k - this.f.e + 12 - 1, 0);
        }

        this.a(var1, var3, 1, 1, 1, 3, 3, 7, ajz.a, ajz.a, false);
        this.a(var1, var3, 1, 5, 1, 3, 9, 3, ajz.a, ajz.a, false);
        this.a(var1, var3, 1, 0, 0, 3, 0, 8, ajz.e, ajz.e, false);
        this.a(var1, var3, 1, 1, 0, 3, 10, 0, ajz.e, ajz.e, false);
        this.a(var1, var3, 0, 1, 1, 0, 10, 3, ajz.e, ajz.e, false);
        this.a(var1, var3, 4, 1, 1, 4, 10, 3, ajz.e, ajz.e, false);
        this.a(var1, var3, 0, 0, 4, 0, 4, 7, ajz.e, ajz.e, false);
        this.a(var1, var3, 4, 0, 4, 4, 4, 7, ajz.e, ajz.e, false);
        this.a(var1, var3, 1, 1, 8, 3, 4, 8, ajz.e, ajz.e, false);
        this.a(var1, var3, 1, 5, 4, 3, 10, 4, ajz.e, ajz.e, false);
        this.a(var1, var3, 1, 5, 5, 3, 5, 7, ajz.e, ajz.e, false);
        this.a(var1, var3, 0, 9, 0, 4, 9, 4, ajz.e, ajz.e, false);
        this.a(var1, var3, 0, 4, 0, 4, 4, 4, ajz.e, ajz.e, false);
        this.a(var1, ajz.e, 0, 0, 11, 2, var3);
        this.a(var1, ajz.e, 0, 4, 11, 2, var3);
        this.a(var1, ajz.e, 0, 2, 11, 0, var3);
        this.a(var1, ajz.e, 0, 2, 11, 4, var3);
        this.a(var1, ajz.e, 0, 1, 1, 6, var3);
        this.a(var1, ajz.e, 0, 1, 1, 7, var3);
        this.a(var1, ajz.e, 0, 2, 1, 7, var3);
        this.a(var1, ajz.e, 0, 3, 1, 6, var3);
        this.a(var1, ajz.e, 0, 3, 1, 7, var3);
        this.a(var1, ajz.ar, this.a(ajz.ar, 3), 1, 1, 5, var3);
        this.a(var1, ajz.ar, this.a(ajz.ar, 3), 2, 1, 6, var3);
        this.a(var1, ajz.ar, this.a(ajz.ar, 3), 3, 1, 5, var3);
        this.a(var1, ajz.ar, this.a(ajz.ar, 1), 1, 2, 7, var3);
        this.a(var1, ajz.ar, this.a(ajz.ar, 0), 3, 2, 7, var3);
        this.a(var1, ajz.aZ, 0, 0, 2, 2, var3);
        this.a(var1, ajz.aZ, 0, 0, 3, 2, var3);
        this.a(var1, ajz.aZ, 0, 4, 2, 2, var3);
        this.a(var1, ajz.aZ, 0, 4, 3, 2, var3);
        this.a(var1, ajz.aZ, 0, 0, 6, 2, var3);
        this.a(var1, ajz.aZ, 0, 0, 7, 2, var3);
        this.a(var1, ajz.aZ, 0, 4, 6, 2, var3);
        this.a(var1, ajz.aZ, 0, 4, 7, 2, var3);
        this.a(var1, ajz.aZ, 0, 2, 6, 0, var3);
        this.a(var1, ajz.aZ, 0, 2, 7, 0, var3);
        this.a(var1, ajz.aZ, 0, 2, 6, 4, var3);
        this.a(var1, ajz.aZ, 0, 2, 7, 4, var3);
        this.a(var1, ajz.aZ, 0, 0, 3, 6, var3);
        this.a(var1, ajz.aZ, 0, 4, 3, 6, var3);
        this.a(var1, ajz.aZ, 0, 2, 3, 8, var3);
        this.a(var1, ajz.aa, 0, 2, 4, 7, var3);
        this.a(var1, ajz.aa, 0, 1, 4, 6, var3);
        this.a(var1, ajz.aa, 0, 3, 4, 6, var3);
        this.a(var1, ajz.aa, 0, 2, 4, 5, var3);
        int var4 = this.a(ajz.ap, 4);

        for (int var5 = 1; var5 <= 9; var5++) {
            this.a(var1, ajz.ap, var4, 3, var5, 3, var3);
        }

        this.a(var1, ajz.a, 0, 2, 1, 0, var3);
        this.a(var1, ajz.a, 0, 2, 2, 0, var3);
        this.a(var1, var3, var2, 2, 1, 0, de.b(this.a(ajz.ao, 1)));
        if (this.a(var1, 2, 0, -1, var3).o() == ayc.a && this.a(var1, 2, -1, -1, var3).o() != ayc.a) {
            this.a(var1, ajz.ar, this.a(ajz.ar, 3), 2, 0, -1, var3);
        }

        for (int var7 = 0; var7 < 9; var7++) {
            for (int var6 = 0; var6 < 5; var6++) {
                this.b(var1, var6, 12, var7, var3);
                this.b(var1, ajz.e, 0, var6, -1, var7, var3);
            }
        }

        this.a(var1, var3, 2, 1, 2, 1);
        return true;
    }

    @Override
    protected int c(int var1, int var2) {
        return 2;
    }
}

