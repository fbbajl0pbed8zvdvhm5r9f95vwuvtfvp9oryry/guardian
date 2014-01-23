import java.util.Random;

public class agb extends agd {
    protected agb(int var1, int var2) {
        super(var1, var2, age.j);
        this.b("durability");
    }

    @Override
    public int a(int var1) {
        return 5 + (var1 - 1) * 8;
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
        return var1.g() ? true : super.a(var1);
    }

    public static boolean a(ado var0, int var1, Random var2) {
        return var0.b() instanceof abm && var2.nextFloat() < 0.6F ? false : var2.nextInt(var1 + 1) > 0;
    }
}

