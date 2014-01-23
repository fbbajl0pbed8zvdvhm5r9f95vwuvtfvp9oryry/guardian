import java.util.Random;

public class agt extends agd {
    public agt(int var1, int var2) {
        super(var1, var2, age.e);
        this.b("thorns");
    }

    @Override
    public int a(int var1) {
        return 10 + 20 * (var1 - 1);
    }

    @Override
    public int b(int var1) {
        return super.a(var1) + 50;
    }

    @Override
    public int b() {
        return 3;
    }

    @Override
    public boolean a(ado var1) {
        return var1.b() instanceof abm ? true : super.a(var1);
    }

    @Override
    public void b(sr var1, ru var2, int var3) {
        Random var4 = var1.aK();
        ado var5 = agf.a(agd.j, var1);
        if (a(var3, var4)) {
            var2.a(ri.a((ru)var1), b(var3, var4));
            var2.a("damage.thorns", 0.5F, 1.0F);
            if (var5 != null) {
                var5.a(3, var1);
            }
        } else if (var5 != null) {
            var5.a(1, var1);
        }
    }

    public static boolean a(int var0, Random var1) {
        return var0 <= 0 ? false : var1.nextFloat() < 0.15F * var0;
    }

    public static int b(int var0, Random var1) {
        return var0 > 10 ? var0 - 10 : 1 + var1.nextInt(4);
    }
}

