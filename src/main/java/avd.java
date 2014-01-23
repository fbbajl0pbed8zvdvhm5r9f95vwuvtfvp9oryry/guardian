import java.util.List;
import java.util.Random;

public class avd extends ava {
    public avd() {
    }

    public avd(int var1, Random var2, atz var3, de var4) {
        super(var1);
        this.g = var4;
        this.f = var3;
    }

    @Override
    public void a(awr var1, List var2, Random var3) {
        this.c((ave)var1, var2, var3, 6, 2, false);
    }

    public static avd a(List var0, Random var1, int var2, int var3, int var4, int var5, de var6) {
        atz var7 = atz.a(var2, var3, var4, -2, 0, 0, 7, 11, 7, var6);
        return a(var7) && awr.a(var0, var7) == null ? new avd(var5, var1, var7, var6) : null;
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        this.a(var1, var3, 0, 0, 0, 6, 1, 6, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 0, 2, 0, 6, 10, 6, ajz.a, ajz.a, false);
        this.a(var1, var3, 0, 2, 0, 1, 8, 0, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 5, 2, 0, 6, 8, 0, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 0, 2, 1, 0, 8, 6, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 6, 2, 1, 6, 8, 6, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 1, 2, 6, 5, 8, 6, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 0, 3, 2, 0, 5, 4, ajz.bk, ajz.bk, false);
        this.a(var1, var3, 6, 3, 2, 6, 5, 2, ajz.bk, ajz.bk, false);
        this.a(var1, var3, 6, 3, 4, 6, 5, 4, ajz.bk, ajz.bk, false);
        this.a(var1, ajz.bj, 0, 5, 2, 5, var3);
        this.a(var1, var3, 4, 2, 5, 4, 3, 5, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 3, 2, 5, 3, 4, 5, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 2, 2, 5, 2, 5, 5, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 1, 2, 5, 1, 6, 5, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 1, 7, 1, 5, 7, 4, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 6, 8, 2, 6, 8, 4, ajz.a, ajz.a, false);
        this.a(var1, var3, 2, 6, 0, 4, 8, 0, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 2, 5, 0, 4, 5, 0, ajz.bk, ajz.bk, false);

        for (int var4 = 0; var4 <= 6; var4++) {
            for (int var5 = 0; var5 <= 6; var5++) {
                this.b(var1, ajz.bj, 0, var4, -1, var5, var3);
            }
        }

        return true;
    }
}

