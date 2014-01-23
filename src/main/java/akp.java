import java.util.Random;

public class akp extends ajo {
    public akp() {
        super(ayc.f);
    }

    @Override
    public app a(ahn var1, int var2) {
        return new apw();
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        if (!var1.C) {
            boolean var4 = var1.y(var2);
            int var5 = var1.g(var2);
            boolean var6 = (var5 & 1) != 0;
            if (var4 && !var6) {
                var1.a(var2, var5 | 1, 4);
                var1.a(var2, this, this.a(var1));
            } else if (!var4 && var6) {
                var1.a(var2, var5 & -2, 4);
            }
        }
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        app var4 = var1.r(var2);
        if (var4 != null && var4 instanceof apw) {
            agz var5 = ((apw)var4).a();
            var5.a(var1);
            var1.f(var2, this);
        }
    }

    @Override
    public int a(ahn var1) {
        return 1;
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        apw var8 = (apw)var1.r(var2);
        if (var8 != null) {
            var3.a(var8);
        }

        return true;
    }

    @Override
    public boolean M() {
        return true;
    }

    @Override
    public int f(ahn var1, cw var2, int var3) {
        app var4 = var1.r(var2);
        return var4 != null && var4 instanceof apw ? ((apw)var4).a().h() : 0;
    }

    @Override
    public void a(ahn var1, cw var2, sr var3, ado var4) {
        apw var5 = (apw)var1.r(var2);
        if (var4.u()) {
            var5.a().b(var4.s());
        }
    }

    @Override
    public int a(Random var1) {
        return 0;
    }
}

