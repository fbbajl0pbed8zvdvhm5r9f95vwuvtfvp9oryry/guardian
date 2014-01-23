import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class apc extends aju {
    public apc() {
        super(ayc.q);
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 0.15625F, 1.0F);
        this.a(true);
    }

    @Override
    public int a(ahn var1) {
        return 10;
    }

    @Override
    public bbd a(ahn var1, cw var2) {
        return null;
    }

    @Override
    public boolean c() {
        return false;
    }

    @Override
    public boolean d() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.d;
    }

    @Override
    public int b() {
        return 30;
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return adp.F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        return adp.F;
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        int var4 = var1.g(var2);
        boolean var5 = (var4 & 2) == 2;
        boolean var6 = !ahn.a(var1, var2.b());
        if (var5 != var6) {
            this.b(var1, var2, var4, 0);
            var1.h(var2);
        }
    }

    @Override
    public void a(ahw var1, cw var2) {
        int var3 = var1.g(var2);
        boolean var4 = (var3 & 4) == 4;
        boolean var5 = (var3 & 2) == 2;
        if (!var5) {
            this.a(0.0F, 0.0F, 0.0F, 1.0F, 0.09375F, 1.0F);
        } else if (!var4) {
            this.a(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
        } else {
            this.a(0.0F, 0.0625F, 0.0F, 1.0F, 0.15625F, 1.0F);
        }
    }

    @Override
    public void b_(ahn var1, cw var2) {
        int var3 = ahn.a(var1, var2.b()) ? 0 : 2;
        var1.a(var2, var3, 3);
        this.a(var1, var2, var3);
    }

    @Override
    public void a(ahn var1, cw var2, aju var3, int var4) {
        this.a(var1, var2, var4 | 1);
    }

    @Override
    public void a(ahn var1, cw var2, int var3, zh var4) {
        if (!var1.C) {
            if (var4.bG() != null && var4.bG().b() == adp.aZ) {
                var1.a(var2, var3 | 8, 4);
            }
        }
    }

    private void a(ahn var1, cw var2, int var3) {
        for (int var4 = 0; var4 < 2; var4++) {
            de var5 = de.b(var4);

            for (int var6 = 1; var6 < 42; var6++) {
                cw var7 = var2.a(var5, var6);
                aju var8 = var1.c(var7);
                if (var8 == ajz.bC) {
                    int var9 = var1.g(var7) & 3;
                    if (var9 == var5.c().b()) {
                        ajz.bC.a(var1, var7, false, var1.g(var7), true, var6, var3);
                    }
                    break;
                }

                if (var8 != ajz.bD) {
                    break;
                }
            }
        }
    }

    @Override
    public void a(ahn var1, cw var2, ru var3) {
        if (!var1.C) {
            if ((var1.g(var2) & 1) != 1) {
                this.l(var1, var2);
            }
        }
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        if (!var1.C) {
            if ((var1.g(var2) & 1) == 1) {
                this.l(var1, var2);
            }
        }
    }

    private void l(ahn var1, cw var2) {
        int var3 = var1.g(var2);
        boolean var4 = (var3 & 1) == 1;
        boolean var5 = false;
        List var6 = var1.b(null, new bbd(var2.n() + this.B, var2.o() + this.C, var2.p() + this.D, var2.n() + this.E, var2.o() + this.F, var2.p() + this.G));
        if (!var6.isEmpty()) {
            for (ru var8 : var6) {
                if (!var8.az()) {
                    var5 = true;
                    break;
                }
            }
        }

        if (var5 && !var4) {
            var3 |= 1;
        }

        if (!var5 && var4) {
            var3 &= -2;
        }

        if (var5 != var4) {
            var1.a(var2, var3, 3);
            this.a(var1, var2, var3);
        }

        if (var5) {
            var1.a(var2, this, this.a(var1));
        }
    }

    @Environment(EnvType.CLIENT)
    public static boolean a(ahw var0, cw var1, int var2, de var3) {
        cw var4 = var1.a(var3);
        aju var5 = var0.c(var4);
        boolean var6 = (var2 & 2) == 2;
        if (var5 == ajz.bC) {
            return de.b(var0.g(var4) & 3) == var3.c();
        } else if (var5 == ajz.bD) {
            int var7 = var0.g(var4);
            boolean var8 = (var7 & 2) == 2;
            return var6 == var8;
        } else {
            return false;
        }
    }
}

