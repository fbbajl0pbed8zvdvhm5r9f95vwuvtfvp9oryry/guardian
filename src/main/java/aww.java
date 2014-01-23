import java.util.List;
import java.util.Random;

public class aww extends awu {
    private boolean c;

    public aww() {
    }

    public aww(ahn var1, Random var2, int var3, int var4, int var5) {
        super(var3, var4);
        List var6 = awx.a(var2, var5);
        axj var7 = new axj(var1.v(), 0, var2, (var3 << 4) + 2, (var4 << 4) + 2, var6, var5);
        this.a.add(var7);
        var7.a(var7, this.a, var2);
        List var8 = var7.j;
        List var9 = var7.i;

        while (!var8.isEmpty() || !var9.isEmpty()) {
            if (var8.isEmpty()) {
                int var10 = var2.nextInt(var9.size());
                awr var11 = (awr)var9.remove(var10);
                var11.a(var7, this.a, var2);
            } else {
                int var13 = var2.nextInt(var8.size());
                awr var15 = (awr)var8.remove(var13);
                var15.a(var7, this.a, var2);
            }
        }

        this.c();
        int var14 = 0;

        for (awr var12 : this.a) {
            if (!(var12 instanceof axn)) {
                var14++;
            }
        }

        this.c = var14 > 2;
    }

    @Override
    public boolean d() {
        return this.c;
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        var1.a("Valid", this.c);
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        this.c = var1.n("Valid");
    }
}

