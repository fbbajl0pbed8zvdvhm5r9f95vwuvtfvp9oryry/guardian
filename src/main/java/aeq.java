import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aeq extends abs {
    private final boolean b;
    private final ama c;
    private final ama d;

    public aeq(aju var1, ama var2, ama var3, boolean var4) {
        super(var1);
        this.c = var2;
        this.d = var3;
        this.b = var4;
        this.f(0);
        this.a(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu b_(int var1) {
        return aju.a(this).a(de.c, var1);
    }

    @Override
    public int a(int var1) {
        return var1;
    }

    @Override
    public String a(ado var1) {
        return this.c.b(var1.k());
    }

    @Override
    public boolean a(ado var1, zh var2, ahn var3, cw var4, de var5, float var6, float var7, float var8) {
        if (this.b) {
            return super.a(var1, var2, var3, var4, var5, var6, var7, var8);
        }

        if (var1.b == 0) {
            return false;
        }

        if (!var2.a(var4, var5, var1)) {
            return false;
        }

        aju var9 = var3.c(var4);
        int var10 = var3.g(var4);
        int var11 = var10 & 7;
        boolean var12 = (var10 & 8) != 0;
        if ((var5 == de.b && !var12 || var5 == de.a && var12) && var9 == this.c && var11 == var1.k()) {
            if (var3.b(this.d.a(var3, var4)) && var3.d(var4, this.d, var11, 3)) {
                var3.a(var4.n() + 0.5F, var4.o() + 0.5F, var4.p() + 0.5F, this.d.H.b(), (this.d.H.c() + 1.0F) / 2.0F, this.d.H.d() * 0.8F);
                var1.b--;
            }

            return true;
        } else {
            return this.a(var1, var2, var3, var4, var5) ? true : super.a(var1, var2, var3, var4, var5, var6, var7, var8);
        }
    }

    private boolean a(ado var1, zh var2, ahn var3, cw var4, de var5) {
        var4 = var4.a(var5);
        aju var6 = var3.c(var4);
        int var7 = var3.g(var4);
        int var8 = var7 & 7;
        if (var6 == this.c && var8 == var1.k()) {
            if (var3.b(this.d.a(var3, var4)) && var3.d(var4, this.d, var8, 3)) {
                var3.a(var4.n() + 0.5F, var4.o() + 0.5F, var4.p() + 0.5F, this.d.H.b(), (this.d.H.c() + 1.0F) / 2.0F, this.d.H.d() * 0.8F);
                var1.b--;
            }

            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean a(ahn var1, cw var2, de var3, zh var4, ado var5) {
        cw var6 = var2;
        aju var7 = var1.c(var2);
        int var8 = var1.g(var2);
        int var9 = var8 & 7;
        boolean var10 = (var8 & 8) != 0;
        if ((var3 == de.b && !var10 || var3 == de.a && var10) && var7 == this.c && var9 == var5.k()) {
            return true;
        }

        var2 = var2.a(var3);
        aju var11 = var1.c(var2);
        int var12 = var1.g(var2);
        var9 = var12 & 7;
        return var11 == this.c && var9 == var5.k() ? true : super.a(var1, var6, var3, var4, var5);
    }
}

