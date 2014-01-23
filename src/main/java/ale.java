import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ale extends aju {
    @Environment(EnvType.CLIENT)
    private qu[] a;
    @Environment(EnvType.CLIENT)
    private qu[] b;

    protected ale(ayc var1) {
        super(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        return this.b[0];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu e(ahw var1, cw var2, de var3) {
        if (var3 != de.b && var3 != de.a) {
            int var4 = h(var1, var2);
            de var5 = c(var4 & 3);
            boolean var6 = (var4 & 4) != 0;
            boolean var7 = false;
            boolean var8 = (var4 & 8) != 0;
            if (var6) {
                if (var5.e() == var3) {
                    var7 = true;
                }
            } else {
                if (var5 == var3) {
                    var7 = true;
                }

                if ((var4 & 16) != 0) {
                    var7 = !var7;
                }
            }

            int var9 = var7 ? 1 : 0;
            return var8 ? this.a[var9] : this.b[var9];
        } else {
            return this.b[0];
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.a = new qu[2];
        this.b = new qu[2];
        this.a[0] = var1.a(this.N() + "_upper");
        this.b[0] = var1.a(this.N() + "_lower");
        this.a[1] = new qt(this.a[0], true, false);
        this.b[1] = new qt(this.b[0], true, false);
    }

    @Override
    public boolean c() {
        return false;
    }

    @Override
    public boolean b(ahw var1, cw var2) {
        int var3 = h(var1, var2);
        return (var3 & 4) != 0;
    }

    @Override
    public boolean d() {
        return false;
    }

    @Override
    public int b() {
        return 7;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public bbd f(ahn var1, cw var2) {
        this.a((ahw)var1, var2);
        return super.f(var1, var2);
    }

    @Override
    public bbd a(ahn var1, cw var2) {
        this.a((ahw)var1, var2);
        return super.a(var1, var2);
    }

    @Override
    public void a(ahw var1, cw var2) {
        this.d(h(var1, var2));
    }

    public static int e(ahw var0, cw var1) {
        return h(var0, var1) & 3;
    }

    public boolean f(ahw var1, cw var2) {
        return (h(var1, var2) & 4) != 0;
    }

    public boolean g(ahw var1, cw var2) {
        return (h(var1, var2) & 32) != 0;
    }

    public void a(ahn var1, cw var2, boolean var3) {
        if (this.g(var1, var2) != var3) {
            int var4 = h(var1, var2);
            cw var5 = (var4 & 8) == 0 ? var2.a() : var2;
            int var6 = var1.g(var5);
            var6 ^= 2;
            var1.a(var5, var6, 2);
        }
    }

    private void d(int var1) {
        float var2 = 0.1875F;
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F);
        de var3 = c(var1 & 3);
        boolean var4 = (var1 & 4) != 0;
        boolean var5 = (var1 & 16) != 0;
        if (var4) {
            if (var3 == de.f) {
                if (!var5) {
                    this.a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var2);
                } else {
                    this.a(0.0F, 0.0F, 1.0F - var2, 1.0F, 1.0F, 1.0F);
                }
            } else if (var3 == de.d) {
                if (!var5) {
                    this.a(1.0F - var2, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                } else {
                    this.a(0.0F, 0.0F, 0.0F, var2, 1.0F, 1.0F);
                }
            } else if (var3 == de.e) {
                if (!var5) {
                    this.a(0.0F, 0.0F, 1.0F - var2, 1.0F, 1.0F, 1.0F);
                } else {
                    this.a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var2);
                }
            } else if (var3 == de.c) {
                if (!var5) {
                    this.a(0.0F, 0.0F, 0.0F, var2, 1.0F, 1.0F);
                } else {
                    this.a(1.0F - var2, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                }
            }
        } else if (var3 == de.f) {
            this.a(0.0F, 0.0F, 0.0F, var2, 1.0F, 1.0F);
        } else if (var3 == de.d) {
            this.a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var2);
        } else if (var3 == de.e) {
            this.a(1.0F - var2, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        } else if (var3 == de.c) {
            this.a(0.0F, 0.0F, 1.0F - var2, 1.0F, 1.0F, 1.0F);
        }
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        if (this.J == ayc.f) {
            return true;
        }

        int var8 = h(var1, var2);
        int var9 = var8 & 7;
        var9 ^= 4;
        if ((var8 & 8) == 0) {
            var1.a(var2, var9, 2);
            var1.b(var2, var2);
        } else {
            var1.a(var2.b(), var9, 2);
            var1.b(var2.b(), var2);
        }

        var1.a(var3, 1003, var2, 0);
        return true;
    }

    public void b(ahn var1, cw var2, boolean var3) {
        int var4 = h(var1, var2);
        boolean var5 = (var4 & 4) != 0;
        if (var5 != var3) {
            int var6 = var4 & 7;
            var6 ^= 4;
            if ((var4 & 8) == 0) {
                var1.a(var2, var6, 2);
                var1.b(var2, var2);
            } else {
                var1.a(var2.b(), var6, 2);
                var1.b(var2.b(), var2);
            }

            var1.a(null, 1003, var2, 0);
        }
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        int var4 = var1.g(var2);
        if (b(var4)) {
            cw var5 = var2.b();
            if (var1.c(var5) != this) {
                var1.h(var2);
            }

            if (var3 != this) {
                this.a(var1, var5, var3);
            }
        } else {
            boolean var9 = false;
            cw var6 = var2.a();
            aju var7 = var1.c(var6);
            if (var7 != this) {
                var1.h(var2);
                var9 = true;
            }

            if (!ahn.a(var1, var2.b())) {
                var1.h(var2);
                var9 = true;
                if (var7 == this) {
                    var1.h(var6);
                }
            }

            if (var9) {
                if (!var1.C) {
                    this.b(var1, var2, var4, 0);
                }
            } else {
                boolean var8 = var1.y(var2) || var1.y(var6);
                if ((var8 || var3.e()) && var3 != this && var8 != this.g(var1, var2)) {
                    this.a(var1, var2, var8);
                    this.b(var1, var2, var8);
                }
            }
        }
    }

    protected static boolean b(int var0) {
        return (var0 & 8) != 0;
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        if (b(var1)) {
            return null;
        } else {
            return this.J == ayc.f ? adp.aw : adp.aq;
        }
    }

    @Override
    public bbe a(ahn var1, cw var2, bbg var3, bbg var4) {
        this.a((ahw)var1, var2);
        return super.a(var1, var2, var3, var4);
    }

    @Override
    public boolean b(ahn var1, cw var2) {
        return var2.o() >= 255 ? false : ahn.a(var1, var2.b()) && super.b(var1, var2) && super.b(var1, var2.a());
    }

    @Override
    public int g() {
        return 1;
    }

    public static int h(ahw var0, cw var1) {
        int var2 = var0.g(var1);
        boolean var3 = b(var2);
        int var4 = var3 ? var0.g(var1.b()) : var2;
        int var5 = var3 ? var2 : var0.g(var1.a());
        boolean var6 = (var5 & 1) != 0;
        boolean var7 = (var5 & 2) != 0;
        return var4 & 7 | (var3 ? 8 : 0) | (var6 ? 16 : 0) | (var7 ? 32 : 0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        return this.J == ayc.f ? adp.aw : adp.aq;
    }

    @Override
    public void a(ahn var1, cw var2, int var3, zh var4) {
        cw var5 = var2.b();
        if (var4.bE.d && b(var3) && var1.c(var5) == this) {
            var1.h(var5);
        }
    }

    public static int d(de var0) {
        return var0.d().b();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.c;
    }

    public static de c(int var0) {
        return de.b(var0).e();
    }
}

