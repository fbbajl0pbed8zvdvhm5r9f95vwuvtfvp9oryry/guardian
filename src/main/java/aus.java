import java.util.List;
import java.util.Random;

public class aus extends ava {
    public aus() {
    }

    public aus(int var1, Random var2, atz var3, de var4) {
        super(var1);
        this.g = var4;
        this.f = var3;
    }

    @Override
    public void a(awr var1, List var2, Random var3) {
        this.a((ave)var1, var2, var3, 5, 3, true);
    }

    public static aus a(List var0, Random var1, int var2, int var3, int var4, de var5, int var6) {
        atz var7 = atz.a(var2, var3, var4, -5, -3, 0, 13, 14, 13, var5);
        return a(var7) && awr.a(var0, var7) == null ? new aus(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        this.a(var1, var3, 0, 3, 0, 12, 4, 12, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 0, 5, 0, 12, 13, 12, ajz.a, ajz.a, false);
        this.a(var1, var3, 0, 5, 0, 1, 12, 12, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 11, 5, 0, 12, 12, 12, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 2, 5, 11, 4, 12, 12, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 8, 5, 11, 10, 12, 12, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 5, 9, 11, 7, 12, 12, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 2, 5, 0, 4, 12, 1, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 8, 5, 0, 10, 12, 1, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 5, 9, 0, 7, 12, 1, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 2, 11, 2, 10, 12, 10, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 5, 8, 0, 7, 8, 0, ajz.bk, ajz.bk, false);

        for (byte var4 = 1; var4 <= 11; var4 += 2) {
            this.a(var1, var3, var4, 10, 0, var4, 11, 0, ajz.bk, ajz.bk, false);
            this.a(var1, var3, var4, 10, 12, var4, 11, 12, ajz.bk, ajz.bk, false);
            this.a(var1, var3, 0, 10, var4, 0, 11, var4, ajz.bk, ajz.bk, false);
            this.a(var1, var3, 12, 10, var4, 12, 11, var4, ajz.bk, ajz.bk, false);
            this.a(var1, ajz.bj, 0, var4, 13, 0, var3);
            this.a(var1, ajz.bj, 0, var4, 13, 12, var3);
            this.a(var1, ajz.bj, 0, 0, 13, var4, var3);
            this.a(var1, ajz.bj, 0, 12, 13, var4, var3);
            this.a(var1, ajz.bk, 0, var4 + 1, 13, 0, var3);
            this.a(var1, ajz.bk, 0, var4 + 1, 13, 12, var3);
            this.a(var1, ajz.bk, 0, 0, 13, var4 + 1, var3);
            this.a(var1, ajz.bk, 0, 12, 13, var4 + 1, var3);
        }

        this.a(var1, ajz.bk, 0, 0, 13, 0, var3);
        this.a(var1, ajz.bk, 0, 0, 13, 12, var3);
        this.a(var1, ajz.bk, 0, 0, 13, 0, var3);
        this.a(var1, ajz.bk, 0, 12, 13, 0, var3);

        for (byte var6 = 3; var6 <= 9; var6 += 2) {
            this.a(var1, var3, 1, 7, var6, 1, 8, var6, ajz.bk, ajz.bk, false);
            this.a(var1, var3, 11, 7, var6, 11, 8, var6, ajz.bk, ajz.bk, false);
        }

        this.a(var1, var3, 4, 2, 0, 8, 2, 12, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 0, 2, 4, 12, 2, 8, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 4, 0, 0, 8, 1, 3, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 4, 0, 9, 8, 1, 12, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 0, 0, 4, 3, 1, 8, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 9, 0, 4, 12, 1, 8, ajz.bj, ajz.bj, false);

        for (int var7 = 4; var7 <= 8; var7++) {
            for (int var5 = 0; var5 <= 2; var5++) {
                this.b(var1, ajz.bj, 0, var7, -1, var5, var3);
                this.b(var1, ajz.bj, 0, var7, -1, 12 - var5, var3);
            }
        }

        for (int var8 = 0; var8 <= 2; var8++) {
            for (int var10 = 4; var10 <= 8; var10++) {
                this.b(var1, ajz.bj, 0, var8, -1, var10, var3);
                this.b(var1, ajz.bj, 0, 12 - var8, -1, var10, var3);
            }
        }

        this.a(var1, var3, 5, 5, 5, 7, 5, 7, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 6, 1, 6, 6, 4, 6, ajz.a, ajz.a, false);
        this.a(var1, ajz.bj, 0, 6, 0, 6, var3);
        this.a(var1, ajz.k, 0, 6, 5, 6, var3);
        cw var9 = new cw(this.a(6, 6), this.a(5), this.b(6, 6));
        if (var3.b(var9)) {
            var1.a(ajz.k, var9, var2);
        }

        return true;
    }
}

