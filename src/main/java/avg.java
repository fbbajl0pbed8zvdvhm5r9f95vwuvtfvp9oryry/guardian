import java.util.Random;

public class avg extends awu {
    public avg() {
    }

    public avg(ahn var1, Random var2, int var3, int var4) {
        super(var3, var4);
        aif var5 = var1.a(new cw(var3 * 16 + 8, 0, var4 * 16 + 8));
        if (var5 == aif.J || var5 == aif.K) {
            avk var8 = new avk(var2, var3 * 16, var4 * 16);
            this.a.add(var8);
        } else if (var5 == aif.u) {
            avn var6 = new avn(var2, var3 * 16, var4 * 16);
            this.a.add(var6);
        } else if (var5 == aif.q || var5 == aif.F) {
            avj var7 = new avj(var2, var3 * 16, var4 * 16);
            this.a.add(var7);
        }

        this.c();
    }
}

