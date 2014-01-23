import java.util.Random;

public class asa {
    protected int a = 8;
    protected Random b = new Random();
    protected ahn c;

    public void a(aqw var1, ahn var2, int var3, int var4, aju[] var5) {
        int var6 = this.a;
        this.c = var2;
        this.b.setSeed(var2.I());
        long var7 = this.b.nextLong();
        long var9 = this.b.nextLong();

        for (int var11 = var3 - var6; var11 <= var3 + var6; var11++) {
            for (int var12 = var4 - var6; var12 <= var4 + var6; var12++) {
                long var13 = var11 * var7;
                long var15 = var12 * var9;
                this.b.setSeed(var13 ^ var15 ^ var2.I());
                this.a(var2, var11, var12, var3, var4, var5);
            }
        }
    }

    protected void a(ahn var1, int var2, int var3, int var4, int var5, aju[] var6) {
    }
}

