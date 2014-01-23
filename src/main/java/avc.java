import java.util.List;
import java.util.Random;

public class avc extends ava {
    public avc() {
    }

    public avc(int var1, Random var2, atz var3, de var4) {
        super(var1);
        this.g = var4;
        this.f = var3;
    }

    @Override
    public void a(awr var1, List var2, Random var3) {
        this.a((ave)var1, var2, var3, 2, 0, false);
        this.b((ave)var1, var2, var3, 0, 2, false);
        this.c((ave)var1, var2, var3, 0, 2, false);
    }

    public static avc a(List var0, Random var1, int var2, int var3, int var4, de var5, int var6) {
        atz var7 = atz.a(var2, var3, var4, -2, 0, 0, 7, 9, 7, var5);
        return a(var7) && awr.a(var0, var7) == null ? new avc(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        this.a(var1, var3, 0, 0, 0, 6, 1, 6, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 0, 2, 0, 6, 7, 6, ajz.a, ajz.a, false);
        this.a(var1, var3, 0, 2, 0, 1, 6, 0, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 0, 2, 6, 1, 6, 6, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 5, 2, 0, 6, 6, 0, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 5, 2, 6, 6, 6, 6, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 0, 2, 0, 0, 6, 1, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 0, 2, 5, 0, 6, 6, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 6, 2, 0, 6, 6, 1, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 6, 2, 5, 6, 6, 6, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 2, 6, 0, 4, 6, 0, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 2, 5, 0, 4, 5, 0, ajz.bk, ajz.bk, false);
        this.a(var1, var3, 2, 6, 6, 4, 6, 6, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 2, 5, 6, 4, 5, 6, ajz.bk, ajz.bk, false);
        this.a(var1, var3, 0, 6, 2, 0, 6, 4, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 0, 5, 2, 0, 5, 4, ajz.bk, ajz.bk, false);
        this.a(var1, var3, 6, 6, 2, 6, 6, 4, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 6, 5, 2, 6, 5, 4, ajz.bk, ajz.bk, false);

        for (int var4 = 0; var4 <= 6; var4++) {
            for (int var5 = 0; var5 <= 6; var5++) {
                this.b(var1, ajz.bj, 0, var4, -1, var5, var3);
            }
        }

        return true;
    }
}

