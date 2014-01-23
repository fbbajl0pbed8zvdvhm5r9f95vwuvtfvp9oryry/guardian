import java.util.List;
import java.util.Random;

public class aun extends ava {
    public aun() {
    }

    public aun(int var1, Random var2, atz var3, de var4) {
        super(var1);
        this.g = var4;
        this.f = var3;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected aun(Random var1, int var2, int var3) {
        super(0);
        this.g = de.b(var1.nextInt(4));
        switch (this.g) {
            case c:
            case d:
                this.f = new atz(var2, 64, var3, var2 + 19 - 1, 73, var3 + 19 - 1);
                break;
            default:
                this.f = new atz(var2, 64, var3, var2 + 19 - 1, 73, var3 + 19 - 1);
        }
    }

    @Override
    public void a(awr var1, List var2, Random var3) {
        this.a((ave)var1, var2, var3, 8, 3, false);
        this.b((ave)var1, var2, var3, 3, 8, false);
        this.c((ave)var1, var2, var3, 3, 8, false);
    }

    public static aun a(List var0, Random var1, int var2, int var3, int var4, de var5, int var6) {
        atz var7 = atz.a(var2, var3, var4, -8, -3, 0, 19, 10, 19, var5);
        return a(var7) && awr.a(var0, var7) == null ? new aun(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        this.a(var1, var3, 7, 3, 0, 11, 4, 18, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 0, 3, 7, 18, 4, 11, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 8, 5, 0, 10, 7, 18, ajz.a, ajz.a, false);
        this.a(var1, var3, 0, 5, 8, 18, 7, 10, ajz.a, ajz.a, false);
        this.a(var1, var3, 7, 5, 0, 7, 5, 7, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 7, 5, 11, 7, 5, 18, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 11, 5, 0, 11, 5, 7, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 11, 5, 11, 11, 5, 18, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 0, 5, 7, 7, 5, 7, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 11, 5, 7, 18, 5, 7, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 0, 5, 11, 7, 5, 11, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 11, 5, 11, 18, 5, 11, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 7, 2, 0, 11, 2, 5, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 7, 2, 13, 11, 2, 18, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 7, 0, 0, 11, 1, 3, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 7, 0, 15, 11, 1, 18, ajz.bj, ajz.bj, false);

        for (int var4 = 7; var4 <= 11; var4++) {
            for (int var5 = 0; var5 <= 2; var5++) {
                this.b(var1, ajz.bj, 0, var4, -1, var5, var3);
                this.b(var1, ajz.bj, 0, var4, -1, 18 - var5, var3);
            }
        }

        this.a(var1, var3, 0, 2, 7, 5, 2, 11, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 13, 2, 7, 18, 2, 11, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 0, 0, 7, 3, 1, 11, ajz.bj, ajz.bj, false);
        this.a(var1, var3, 15, 0, 7, 18, 1, 11, ajz.bj, ajz.bj, false);

        for (int var6 = 0; var6 <= 2; var6++) {
            for (int var7 = 7; var7 <= 11; var7++) {
                this.b(var1, ajz.bj, 0, var6, -1, var7, var3);
                this.b(var1, ajz.bj, 0, 18 - var6, -1, var7, var3);
            }
        }

        return true;
    }
}

