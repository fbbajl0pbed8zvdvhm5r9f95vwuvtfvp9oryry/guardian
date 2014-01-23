import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class akv extends akd implements aka {
    @Environment(EnvType.CLIENT)
    private qu[] a;

    protected akv() {
        this.a(true);
        float var1 = 0.5F;
        this.a(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 0.25F, 0.5F + var1);
        this.a((ace)null);
        this.c(0.0F);
        this.a(h);
        this.H();
    }

    @Override
    protected boolean a(aju var1) {
        return var1 == ajz.ak;
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        super.b(var1, var2, var3);
        if (var1.l(var2.a()) >= 9) {
            int var4 = var1.g(var2);
            if (var4 < 7) {
                float var5 = this.n(var1, var2);
                if (var3.nextInt((int)(25.0F / var5) + 1) == 0) {
                    var1.a(var2, ++var4, 2);
                }
            }
        }
    }

    public void m(ahn var1, cw var2) {
        int var3 = var1.g(var2) + py.a(var1.r, 2, 5);
        if (var3 > 7) {
            var3 = 7;
        }

        var1.a(var2, var3, 2);
    }

    private float n(ahn var1, cw var2) {
        float var3 = 1.0F;
        aju var4 = var1.c(var2.c());
        aju var5 = var1.c(var2.d());
        aju var6 = var1.c(var2.e());
        aju var7 = var1.c(var2.f());
        aju var8 = var1.c(var2.e().c());
        aju var9 = var1.c(var2.f().c());
        aju var10 = var1.c(var2.f().d());
        aju var11 = var1.c(var2.e().d());
        boolean var12 = var6 == this || var7 == this;
        boolean var13 = var4 == this || var5 == this;
        boolean var14 = var8 == this || var9 == this || var10 == this || var11 == this;

        for (int var15 = -1; var15 <= 1; var15++) {
            for (int var16 = -1; var16 <= 1; var16++) {
                float var17 = 0.0F;
                cw var18 = var2.a(var15, -1, var16);
                if (var1.c(var18) == ajz.ak) {
                    var17 = 1.0F;
                    if (var1.g(var18) > 0) {
                        var17 = 3.0F;
                    }
                }

                if (var15 != 0 || var16 != 0) {
                    var17 /= 4.0F;
                }

                var3 += var17;
            }
        }

        if (var14 || var12 && var13) {
            var3 /= 2.0F;
        }

        return var3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        if (var2 < 0 || var2 > 7) {
            var2 = 7;
        }

        return this.a[var2];
    }

    @Override
    public int b() {
        return 6;
    }

    protected adm h() {
        return adp.N;
    }

    protected adm P() {
        return adp.O;
    }

    @Override
    public void a(ahn var1, cw var2, int var3, float var4, int var5) {
        super.a(var1, var2, var3, var4, 0);
        if (!var1.C) {
            if (var3 >= 7) {
                int var6 = 3 + var5;

                for (int var7 = 0; var7 < var6; var7++) {
                    if (var1.r.nextInt(15) <= var3) {
                        this.a(var1, var2, new ado(this.h(), 1, 0));
                    }
                }
            }
        }
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return var1 == 7 ? this.P() : this.h();
    }

    @Override
    public int a(Random var1) {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        return this.h();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.a = new qu[8];

        for (int var2 = 0; var2 < this.a.length; var2++) {
            this.a[var2] = var1.a(this.N() + "_stage_" + var2);
        }
    }

    @Override
    public boolean a(ahn var1, cw var2, boolean var3) {
        return var1.g(var2) != 7;
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        return true;
    }

    @Override
    public void b(ahn var1, Random var2, cw var3) {
        this.m(var1, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.c;
    }
}

