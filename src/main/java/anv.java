import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class anv extends aoz {
    private boolean a;
    private static Map b = Maps.newHashMap();

    private boolean a(ahn var1, cw var2, boolean var3) {
        if (!b.containsKey(var1)) {
            b.put(var1, Lists.newArrayList());
        }

        List var4 = (List)b.get(var1);
        if (var3) {
            var4.add(new anw(var2, var1.J()));
        }

        int var5 = 0;

        for (int var6 = 0; var6 < var4.size(); var6++) {
            anw var7 = (anw)var4.get(var6);
            if (var7.a.equals(var2) && ++var5 >= 8) {
                return true;
            }
        }

        return false;
    }

    protected anv(boolean var1) {
        this.a = var1;
        this.a(true);
        this.a(null);
    }

    @Override
    public int a(ahn var1) {
        return 2;
    }

    @Override
    public void b_(ahn var1, cw var2) {
        if (var1.g(var2) == 0) {
            super.b_(var1, var2);
        }

        if (this.a) {
            var1.d(var2.b(), this);
            var1.d(var2.a(), this);
            var1.d(var2.e(), this);
            var1.d(var2.f(), this);
            var1.d(var2.c(), this);
            var1.d(var2.d(), this);
        }
    }

    @Override
    public void a(ahn var1, cw var2, aju var3, int var4) {
        if (this.a) {
            var1.d(var2.b(), this);
            var1.d(var2.a(), this);
            var1.d(var2.e(), this);
            var1.d(var2.f(), this);
            var1.d(var2.c(), this);
            var1.d(var2.d(), this);
        }
    }

    @Override
    public int b(ahw var1, cw var2, de var3) {
        if (!this.a) {
            return 0;
        } else {
            int var4 = var1.g(var2);
            if (var4 == 5 && var3 == de.b) {
                return 0;
            } else if (var4 == 3 && var3 == de.d) {
                return 0;
            } else if (var4 == 4 && var3 == de.c) {
                return 0;
            } else if (var4 == 1 && var3 == de.f) {
                return 0;
            } else {
                return var4 == 2 && var3 == de.e ? 0 : 15;
            }
        }
    }

    private boolean m(ahn var1, cw var2) {
        int var3 = var1.g(var2);
        if (var3 == 5 && var1.b(var2.b(), de.a)) {
            return true;
        } else if (var3 == 3 && var1.b(var2.c(), de.c)) {
            return true;
        } else if (var3 == 4 && var1.b(var2.d(), de.d)) {
            return true;
        } else {
            return var3 == 1 && var1.b(var2.e(), de.e) ? true : var3 == 2 && var1.b(var2.f(), de.f);
        }
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        boolean var4 = this.m(var1, var2);
        List var5 = (List)b.get(var1);

        while (var5 != null && !var5.isEmpty() && var1.J() - ((anw)var5.get(0)).b > 60L) {
            var5.remove(0);
        }

        if (this.a) {
            if (var4) {
                var1.d(var2, ajz.az, var1.g(var2), 3);
                if (this.a(var1, var2, true)) {
                    var1.a(var2.n() + 0.5F, var2.o() + 0.5F, var2.p() + 0.5F, "random.fizz", 0.5F, 2.6F + (var1.r.nextFloat() - var1.r.nextFloat()) * 0.8F);

                    for (int var6 = 0; var6 < 5; var6++) {
                        double var7 = var2.n() + var3.nextDouble() * 0.6 + 0.2;
                        double var9 = var2.o() + var3.nextDouble() * 0.6 + 0.2;
                        double var11 = var2.p() + var3.nextDouble() * 0.6 + 0.2;
                        var1.a("smoke", var7, var9, var11, 0.0, 0.0, 0.0);
                    }
                }
            }
        } else if (!var4 && !this.a(var1, var2, false)) {
            var1.d(var2, ajz.aA, var1.g(var2), 3);
        }
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        if (!this.b(var1, var2, var3)) {
            boolean var4 = this.m(var1, var2);
            if (this.a && var4 || !this.a && !var4) {
                var1.a(var2, this, this.a(var1));
            }
        }
    }

    @Override
    public int c(ahw var1, cw var2, de var3) {
        return var3 == de.a ? this.b(var1, var2, var3) : 0;
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return adm.a(ajz.aA);
    }

    @Override
    public boolean e() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(ahn var1, cw var2, Random var3) {
        if (this.a) {
            int var4 = var1.g(var2);
            double var5 = var2.n() + 0.5F + (var3.nextFloat() - 0.5F) * 0.2;
            double var7 = var2.o() + 0.7F + (var3.nextFloat() - 0.5F) * 0.2;
            double var9 = var2.p() + 0.5F + (var3.nextFloat() - 0.5F) * 0.2;
            double var11 = 0.22F;
            double var13 = 0.27F;
            if (var4 == 1) {
                var1.a("reddust", var5 - var13, var7 + var11, var9, 0.0, 0.0, 0.0);
            } else if (var4 == 2) {
                var1.a("reddust", var5 + var13, var7 + var11, var9, 0.0, 0.0, 0.0);
            } else if (var4 == 3) {
                var1.a("reddust", var5, var7 + var11, var9 - var13, 0.0, 0.0, 0.0);
            } else if (var4 == 4) {
                var1.a("reddust", var5, var7 + var11, var9 + var13, 0.0, 0.0, 0.0);
            } else {
                var1.a("reddust", var5, var7, var9, 0.0, 0.0, 0.0);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        return adm.a(ajz.aA);
    }

    @Override
    public boolean c(aju var1) {
        return var1 == ajz.az || var1 == ajz.aA;
    }
}

