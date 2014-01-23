import java.util.List;
import java.util.Random;

public class auo extends ava {
    private int b;

    public auo() {
    }

    public auo(int var1, Random var2, atz var3, de var4) {
        super(var1);
        this.g = var4;
        this.f = var3;
        this.b = var2.nextInt();
    }

    public static auo a(List var0, Random var1, int var2, int var3, int var4, de var5, int var6) {
        atz var7 = atz.a(var2, var3, var4, -1, -3, 0, 5, 10, 8, var5);
        return a(var7) && awr.a(var0, var7) == null ? new auo(var6, var1, var7, var5) : null;
    }

    @Override
    protected void b(ea var1) {
        super.b(var1);
        this.b = var1.f("Seed");
    }

    @Override
    protected void a(ea var1) {
        super.a(var1);
        var1.a("Seed", this.b);
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        Random var4 = new Random(this.b);

        for (int var5 = 0; var5 <= 4; var5++) {
            for (int var6 = 3; var6 <= 4; var6++) {
                int var7 = var4.nextInt(8);
                this.a(var1, var3, var5, var6, 0, var5, var6, var7, ajz.bj, ajz.bj, false);
            }
        }

        int var8 = var4.nextInt(8);
        this.a(var1, var3, 0, 5, 0, 0, 5, var8, ajz.bj, ajz.bj, false);
        var8 = var4.nextInt(8);
        this.a(var1, var3, 4, 5, 0, 4, 5, var8, ajz.bj, ajz.bj, false);

        for (int var10 = 0; var10 <= 4; var10++) {
            int var12 = var4.nextInt(5);
            this.a(var1, var3, var10, 2, 0, var10, 2, var12, ajz.bj, ajz.bj, false);
        }

        for (int var11 = 0; var11 <= 4; var11++) {
            for (int var13 = 0; var13 <= 1; var13++) {
                int var14 = var4.nextInt(3);
                this.a(var1, var3, var11, var13, 0, var11, var13, var14, ajz.bj, ajz.bj, false);
            }
        }

        return true;
    }
}

