import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;

public class awv extends awl {
    public static final List e = Arrays.asList(aif.p, aif.q, aif.X);
    private int f;
    private int g = 32;
    private int h = 8;

    public awv() {
    }

    public awv(Map var1) {
        this();

        for (Entry var3 : var1.entrySet()) {
            if (((String)var3.getKey()).equals("size")) {
                this.f = py.a((String)var3.getValue(), this.f, 0);
            } else if (((String)var3.getKey()).equals("distance")) {
                this.g = py.a((String)var3.getValue(), this.g, this.h + 1);
            }
        }
    }

    @Override
    public String a() {
        return "Village";
    }

    @Override
    protected boolean a(int var1, int var2) {
        int var3 = var1;
        int var4 = var2;
        if (var1 < 0) {
            var1 -= this.g - 1;
        }

        if (var2 < 0) {
            var2 -= this.g - 1;
        }

        int var5 = var1 / this.g;
        int var6 = var2 / this.g;
        Random var7 = this.c.a(var5, var6, 10387312);
        var5 *= this.g;
        var6 *= this.g;
        var5 += var7.nextInt(this.g - this.h);
        var6 += var7.nextInt(this.g - this.h);
        var1 = var3;
        var2 = var4;
        if (var1 == var5 && var2 == var6) {
            boolean var8 = this.c.v().a(var1 * 16 + 8, var2 * 16 + 8, 0, e);
            if (var8) {
                return true;
            }
        }

        return false;
    }

    @Override
    protected awu b(int var1, int var2) {
        return new aww(this.c, this.b, var1, var2, this.f);
    }
}

