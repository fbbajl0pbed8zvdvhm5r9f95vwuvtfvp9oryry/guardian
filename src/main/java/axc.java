import java.util.List;
import java.util.Random;

public class axc extends axm {
    public axc() {
    }

    public axc(axj var1, int var2, Random var3, atz var4, de var5) {
        super(var1, var2);
        this.g = var5;
        this.f = var4;
    }

    public static atz a(axj var0, List var1, Random var2, int var3, int var4, int var5, de var6) {
        atz var7 = atz.a(var3, var4, var5, 0, 0, 0, 3, 4, 2, var6);
        return awr.a(var1, var7) != null ? null : var7;
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        if (this.k < 0) {
            this.k = this.b(var1, var3);
            if (this.k < 0) {
                return true;
            }

            this.f.a(0, this.k - this.f.e + 4 - 1, 0);
        }

        this.a(var1, var3, 0, 0, 0, 2, 3, 1, ajz.a, ajz.a, false);
        this.a(var1, ajz.aJ, 0, 1, 0, 0, var3);
        this.a(var1, ajz.aJ, 0, 1, 1, 0, var3);
        this.a(var1, ajz.aJ, 0, 1, 2, 0, var3);
        this.a(var1, ajz.L, 15, 1, 3, 0, var3);
        this.a(var1, ajz.aa, 0, 0, 3, 0, var3);
        this.a(var1, ajz.aa, 0, 1, 3, 1, var3);
        this.a(var1, ajz.aa, 0, 2, 3, 0, var3);
        this.a(var1, ajz.aa, 0, 1, 3, -1, var3);
        return true;
    }
}

