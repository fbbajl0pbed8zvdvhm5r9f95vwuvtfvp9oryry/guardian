import java.util.List;
import java.util.Random;

public class aup extends ava {
    public aup() {
    }

    public aup(int var1, Random var2, atz var3, de var4) {
        super(var1);
        this.g = var4;
        this.f = var3;
    }

    @Override
    public void a(awr var1, List var2, Random var3) {
        this.a((ave)var1, var2, var3, 1, 3, false);
    }

    public static aup a(List var0, Random var1, int var2, int var3, int var4, de var5, int var6) {
        atz var7 = atz.a(var2, var3, var4, -1, -3, 0, 5, 10, 19, var5);
        return a(var7) && awr.a(var0, var7) == null ? new aup(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        this.a(var1, var3, 0, 3, 0, 4, 4, 18, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 1, 5, 0, 3, 7, 18, ajz.a, ajz.a, false);
        this.a(var1, var3, 0, 5, 0, 0, 5, 18, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 4, 5, 0, 4, 5, 18, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 0, 2, 0, 4, 2, 5, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 0, 2, 13, 4, 2, 18, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 0, 0, 0, 4, 1, 3, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 0, 0, 15, 4, 1, 18, ajz.bj, ajz.bj, false);

        for (int var4 = 0; var4 <= 4; var4++) {
            for (int var5 = 0; var5 <= 2; var5++) {
                this.b(var1, ajz.bj, 0, var4, -1, var5, var3);
                this.b(var1, ajz.bj, 0, var4, -1, 18 - var5, var3);
            }
        }

        this.a(var1, var3, 0, 1, 1, 0, 4, 1, ajz.bk, ajz.bk, false);
        this.a(var1, var3, 0, 3, 4, 0, 4, 4, ajz.bk, ajz.bk, false);
        this.a(var1, var3, 0, 3, 14, 0, 4, 14, ajz.bk, ajz.bk, false);
        this.a(var1, var3, 0, 1, 17, 0, 4, 17, ajz.bk, ajz.bk, false);
        this.a(var1, var3, 4, 1, 1, 4, 4, 1, ajz.bk, ajz.bk, false);
        this.a(var1, var3, 4, 3, 4, 4, 4, 4, ajz.bk, ajz.bk, false);
        this.a(var1, var3, 4, 3, 14, 4, 4, 14, ajz.bk, ajz.bk, false);
        this.a(var1, var3, 4, 1, 17, 4, 4, 17, ajz.bk, ajz.bk, false);
        return true;
    }
}

