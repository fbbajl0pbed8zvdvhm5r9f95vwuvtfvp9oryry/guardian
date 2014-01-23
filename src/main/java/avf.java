import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;

public class avf extends awl {
    private static List e = Arrays.asList(aif.q, aif.F, aif.J, aif.K, aif.u);
    private List f = Lists.newArrayList();
    private int g = 32;
    private int h = 8;

    public avf() {
        this.f.add(new aii(yq.class, 1, 1, 1));
    }

    public avf(Map var1) {
        this();

        for (Entry var3 : var1.entrySet()) {
            if (((String)var3.getKey()).equals("distance")) {
                this.g = py.a((String)var3.getValue(), this.g, this.h + 1);
            }
        }
    }

    @Override
    public String a() {
        return "Temple";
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
        Random var7 = this.c.a(var5, var6, 14357617);
        var5 *= this.g;
        var6 *= this.g;
        var5 += var7.nextInt(this.g - this.h);
        var6 += var7.nextInt(this.g - this.h);
        var1 = var3;
        var2 = var4;
        if (var1 == var5 && var2 == var6) {
            aif var8 = this.c.v().a(new cw(var1 * 16 + 8, 0, var2 * 16 + 8));
            if (var8 == null) {
                return false;
            }

            for (aif var10 : e) {
                if (var8 == var10) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    protected awu b(int var1, int var2) {
        return new avg(this.c, this.b, var1, var2);
    }

    public boolean a(cw var1) {
        awu var2 = this.c(var1);
        if (var2 != null && var2 instanceof avg && !var2.a.isEmpty()) {
            awr var3 = (awr)var2.a.getFirst();
            return var3 instanceof avn;
        } else {
            return false;
        }
    }

    public List b() {
        return this.f;
    }
}

