import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aoe extends akd implements aka {
    public static final String[] a = new String[]{"oak", "spruce", "birch", "jungle", "acacia", "roofed_oak"};
    private static final qu[] b = new qu[a.length];

    protected aoe() {
        float var1 = 0.4F;
        this.a(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, var1 * 2.0F, 0.5F + var1);
        this.a(ace.c);
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        if (!var1.C) {
            super.b(var1, var2, var3);
            if (var1.l(var2.a()) >= 9 && var3.nextInt(7) == 0) {
                this.c(var1, var2, var3);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        var2 &= 7;
        return b[py.a(var2, 0, 5)];
    }

    public void c(ahn var1, cw var2, Random var3) {
        int var4 = var1.g(var2);
        if ((var4 & 8) == 0) {
            var1.a(var2, var4 | 8, 4);
        } else {
            this.d(var1, var2, var3);
        }
    }

    public void d(ahn var1, cw var2, Random var3) {
        int var4 = var1.g(var2) & 7;
        asf var5 = var3.nextInt(10) == 0 ? new asg(true) : new att(true);
        int var6 = 0;
        int var7 = 0;
        boolean var8 = false;
        switch (var4) {
            case 0:
            default:
                break;
            case 1:
                label80:
                for (var6 = 0; var6 >= -1; var6--) {
                    for (var7 = 0; var7 >= -1; var7--) {
                        if (this.a(var1, var2.a(var6, 0, var7), 1)
                            && this.a(var1, var2.a(var6 + 1, 0, var7), 1)
                            && this.a(var1, var2.a(var6, 0, var7 + 1), 1)
                            && this.a(var1, var2.a(var6 + 1, 0, var7 + 1), 1)) {
                            var5 = new atd(false, var3.nextBoolean());
                            var8 = true;
                            break label80;
                        }
                    }
                }

                if (!var8) {
                    var7 = 0;
                    var6 = 0;
                    var5 = new atq(true);
                }
                break;
            case 2:
                var5 = new asi(true, false);
                break;
            case 3:
                label97:
                for (var6 = 0; var6 >= -1; var6--) {
                    for (var7 = 0; var7 >= -1; var7--) {
                        if (this.a(var1, var2.a(var6, 0, var7), 3)
                            && this.a(var1, var2.a(var6 + 1, 0, var7), 3)
                            && this.a(var1, var2.a(var6, 0, var7 + 1), 3)
                            && this.a(var1, var2.a(var6 + 1, 0, var7 + 1), 3)) {
                            var5 = new atc(true, 10, 20, 3, 3);
                            var8 = true;
                            break label97;
                        }
                    }
                }

                if (!var8) {
                    var7 = 0;
                    var6 = 0;
                    var5 = new att(true, 4 + var3.nextInt(7), 3, 3, false);
                }
                break;
            case 4:
                var5 = new atn(true);
                break;
            case 5:
                label114:
                for (var6 = 0; var6 >= -1; var6--) {
                    for (var7 = 0; var7 >= -1; var7--) {
                        if (this.a(var1, var2.a(var6, 0, var7), 5)
                            && this.a(var1, var2.a(var6 + 1, 0, var7), 5)
                            && this.a(var1, var2.a(var6, 0, var7 + 1), 5)
                            && this.a(var1, var2.a(var6 + 1, 0, var7 + 1), 5)) {
                            var5 = new atl(true);
                            var8 = true;
                            break label114;
                        }
                    }
                }

                if (!var8) {
                    return;
                }
        }

        aju var9 = ajz.a;
        if (var8) {
            var1.d(var2.a(var6, 0, var7), var9, 0, 4);
            var1.d(var2.a(var6 + 1, 0, var7), var9, 0, 4);
            var1.d(var2.a(var6, 0, var7 + 1), var9, 0, 4);
            var1.d(var2.a(var6 + 1, 0, var7 + 1), var9, 0, 4);
        } else {
            var1.d(var2, var9, 0, 4);
        }

        if (!var5.a(var1, var3, var2.a(var6, 0, var7))) {
            if (var8) {
                var1.d(var2.a(var6, 0, var7), this, var4, 4);
                var1.d(var2.a(var6 + 1, 0, var7), this, var4, 4);
                var1.d(var2.a(var6, 0, var7 + 1), this, var4, 4);
                var1.d(var2.a(var6 + 1, 0, var7 + 1), this, var4, 4);
            } else {
                var1.d(var2, this, var4, 4);
            }
        }
    }

    public boolean a(ahn var1, cw var2, int var3) {
        return var1.c(var2) == this && (var1.g(var2) & 7) == var3;
    }

    @Override
    public int a(int var1) {
        return py.a(var1 & 7, 0, 5);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(adm var1, ace var2, List var3) {
        var3.add(new ado(var1, 1, 0));
        var3.add(new ado(var1, 1, 1));
        var3.add(new ado(var1, 1, 2));
        var3.add(new ado(var1, 1, 3));
        var3.add(new ado(var1, 1, 4));
        var3.add(new ado(var1, 1, 5));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        for (int var2 = 0; var2 < b.length; var2++) {
            b[var2] = var1.a(this.N() + "_" + a[var2]);
        }
    }

    @Override
    public boolean a(ahn var1, cw var2, boolean var3) {
        return true;
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        return var1.r.nextFloat() < 0.45;
    }

    @Override
    public void b(ahn var1, Random var2, cw var3) {
        this.c(var1, var3, var2);
    }
}

