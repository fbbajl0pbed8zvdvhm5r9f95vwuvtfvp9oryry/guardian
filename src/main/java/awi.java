import java.util.List;
import java.util.Random;

public class awi extends awj {
    public awi() {
    }

    public awi(int var1, Random var2, atz var3, de var4) {
        super(var1);
        this.g = var4;
        this.d = this.a(var2);
        this.f = var3;
    }

    @Override
    public void a(awr var1, List var2, Random var3) {
        this.a((awg)var1, var2, var3, 1, 1);
    }

    public static awi a(List var0, Random var1, int var2, int var3, int var4, de var5, int var6) {
        atz var7 = atz.a(var2, var3, var4, -1, -7, 0, 5, 11, 8, var5);
        return a(var7) && awr.a(var0, var7) == null ? new awi(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        if (this.a(var1, var3)) {
            return false;
        }

        this.a(var1, var3, 0, 0, 0, 4, 10, 7, true, var2, avq.c());
        this.a(var1, var2, var3, this.d, 1, 7, 0);
        this.a(var1, var2, var3, awk.a, 1, 1, 7);
        int var4 = this.a(ajz.ar, 2);

        for (int var5 = 0; var5 < 6; var5++) {
            this.a(var1, ajz.ar, var4, 1, 6 - var5, 1 + var5, var3);
            this.a(var1, ajz.ar, var4, 2, 6 - var5, 1 + var5, var3);
            this.a(var1, ajz.ar, var4, 3, 6 - var5, 1 + var5, var3);
            if (var5 < 5) {
                this.a(var1, ajz.aV, 0, 1, 5 - var5, 1 + var5, var3);
                this.a(var1, ajz.aV, 0, 2, 5 - var5, 1 + var5, var3);
                this.a(var1, ajz.aV, 0, 3, 5 - var5, 1 + var5, var3);
            }
        }

        return true;
    }
}

