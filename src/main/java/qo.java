import java.util.Random;

public class qo extends qn {
    private ado b;
    private int c;
    private int d;

    public qo(adm var1, int var2, int var3, int var4, int var5) {
        super(var5);
        this.b = new ado(var1, 1, var2);
        this.c = var3;
        this.d = var4;
    }

    public qo(ado var1, int var2, int var3, int var4) {
        super(var4);
        this.b = var1;
        this.c = var2;
        this.d = var3;
    }

    public static void a(Random var0, qo[] var1, qq var2, int var3) {
        for (int var4 = 0; var4 < var3; var4++) {
            qo var5 = (qo)qm.a(var0, var1);
            int var6 = var5.c + var0.nextInt(var5.d - var5.c + 1);
            if (var5.b.e() >= var6) {
                ado var9 = var5.b.m();
                var9.b = var6;
                var2.a(var0.nextInt(var2.k_()), var9);
            } else {
                for (int var7 = 0; var7 < var6; var7++) {
                    ado var8 = var5.b.m();
                    var8.b = 1;
                    var2.a(var0.nextInt(var2.k_()), var8);
                }
            }
        }
    }

    public static void a(Random var0, qo[] var1, aqa var2, int var3) {
        for (int var4 = 0; var4 < var3; var4++) {
            qo var5 = (qo)qm.a(var0, var1);
            int var6 = var5.c + var0.nextInt(var5.d - var5.c + 1);
            if (var5.b.e() >= var6) {
                ado var9 = var5.b.m();
                var9.b = var6;
                var2.a(var0.nextInt(var2.k_()), var9);
            } else {
                for (int var7 = 0; var7 < var6; var7++) {
                    ado var8 = var5.b.m();
                    var8.b = 1;
                    var2.a(var0.nextInt(var2.k_()), var8);
                }
            }
        }
    }

    public static qo[] a(qo[] var0, qo... var1) {
        qo[] var2 = new qo[var0.length + var1.length];
        int var3 = 0;

        for (int var4 = 0; var4 < var0.length; var4++) {
            var2[var3++] = var0[var4];
        }

        for (qo var7 : var1) {
            var2[var3++] = var7;
        }

        return var2;
    }
}

