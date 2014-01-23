public class amm extends aju {
    protected amm() {
        super(ayc.q);
        this.a(ace.d);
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

    @Override
    public int b() {
        return 12;
    }

    @Override
    public boolean a(ahn var1, cw var2, de var3) {
        if (var3 == de.a && var1.c(var2.a()).r()) {
            return true;
        } else if (var3 == de.b && ahn.a(var1, var2.b())) {
            return true;
        } else if (var3 == de.c && var1.c(var2.d()).r()) {
            return true;
        } else if (var3 == de.d && var1.c(var2.c()).r()) {
            return true;
        } else {
            return var3 == de.e && var1.c(var2.f()).r() ? true : var3 == de.f && var1.c(var2.e()).r();
        }
    }

    @Override
    public boolean b(ahn var1, cw var2) {
        if (var1.c(var2.e()).r()) {
            return true;
        } else if (var1.c(var2.f()).r()) {
            return true;
        } else if (var1.c(var2.c()).r()) {
            return true;
        } else if (var1.c(var2.d()).r()) {
            return true;
        } else {
            return ahn.a(var1, var2.b()) ? true : var1.c(var2.a()).r();
        }
    }

    @Override
    public int a(ahn var1, cw var2, de var3, float var4, float var5, float var6, int var7) {
        int var8 = var7;
        int var9 = var8 & 8;
        var8 &= 7;
        byte var11 = -1;
        if (var3 == de.a && var1.c(var2.a()).r()) {
            var11 = 0;
        }

        if (var3 == de.b && ahn.a(var1, var2.b())) {
            var11 = 5;
        }

        if (var3 == de.c && var1.c(var2.d()).r()) {
            var11 = 4;
        }

        if (var3 == de.d && var1.c(var2.c()).r()) {
            var11 = 3;
        }

        if (var3 == de.e && var1.c(var2.f()).r()) {
            var11 = 2;
        }

        if (var3 == de.f && var1.c(var2.e()).r()) {
            var11 = 1;
        }

        return var11 + var9;
    }

    @Override
    public void a(ahn var1, cw var2, sr var3, ado var4) {
        int var5 = var1.g(var2);
        int var6 = var5 & 7;
        int var7 = var5 & 8;
        if (var6 == d(de.b)) {
            if ((py.c(var3.y * 4.0F / 360.0F + 0.5) & 1) == 0) {
                var1.a(var2, 5 | var7, 2);
            } else {
                var1.a(var2, 6 | var7, 2);
            }
        } else if (var6 == d(de.a)) {
            if ((py.c(var3.y * 4.0F / 360.0F + 0.5) & 1) == 0) {
                var1.a(var2, 7 | var7, 2);
            } else {
                var1.a(var2, 0 | var7, 2);
            }
        }
    }

    public static int d(de var0) {
        switch (var0) {
            case a:
                return 0;
            case b:
                return 5;
            case c:
                return 4;
            case d:
                return 3;
            case e:
                return 2;
            case f:
                return 1;
            default:
                return -1;
        }
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        if (this.l(var1, var2)) {
            int var4 = var1.g(var2) & 7;
            boolean var5 = false;
            if (!var1.c(var2.e()).r() && var4 == 1) {
                var5 = true;
            }

            if (!var1.c(var2.f()).r() && var4 == 2) {
                var5 = true;
            }

            if (!var1.c(var2.c()).r() && var4 == 3) {
                var5 = true;
            }

            if (!var1.c(var2.d()).r() && var4 == 4) {
                var5 = true;
            }

            if (!ahn.a(var1, var2.b()) && var4 == 5) {
                var5 = true;
            }

            if (!ahn.a(var1, var2.b()) && var4 == 6) {
                var5 = true;
            }

            if (!var1.c(var2.a()).r() && var4 == 0) {
                var5 = true;
            }

            if (!var1.c(var2.a()).r() && var4 == 7) {
                var5 = true;
            }

            if (var5) {
                this.b(var1, var2, var1.g(var2), 0);
                var1.h(var2);
            }
        }
    }

    private boolean l(ahn var1, cw var2) {
        if (!this.b(var1, var2)) {
            this.b(var1, var2, var1.g(var2), 0);
            var1.h(var2);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void a(ahw var1, cw var2) {
        int var3 = var1.g(var2) & 7;
        float var4 = 0.1875F;
        if (var3 == 1) {
            this.a(0.0F, 0.2F, 0.5F - var4, var4 * 2.0F, 0.8F, 0.5F + var4);
        } else if (var3 == 2) {
            this.a(1.0F - var4 * 2.0F, 0.2F, 0.5F - var4, 1.0F, 0.8F, 0.5F + var4);
        } else if (var3 == 3) {
            this.a(0.5F - var4, 0.2F, 0.0F, 0.5F + var4, 0.8F, var4 * 2.0F);
        } else if (var3 == 4) {
            this.a(0.5F - var4, 0.2F, 1.0F - var4 * 2.0F, 0.5F + var4, 0.8F, 1.0F);
        } else if (var3 == 5 || var3 == 6) {
            var4 = 0.25F;
            this.a(0.5F - var4, 0.0F, 0.5F - var4, 0.5F + var4, 0.6F, 0.5F + var4);
        } else if (var3 == 0 || var3 == 7) {
            var4 = 0.25F;
            this.a(0.5F - var4, 0.4F, 0.5F - var4, 0.5F + var4, 1.0F, 0.5F + var4);
        }
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        if (var1.C) {
            return true;
        }

        int var8 = var1.g(var2);
        int var9 = var8 & 7;
        int var10 = 8 - (var8 & 8);
        var1.a(var2, var9 + var10, 3);
        var1.a(var2.n() + 0.5, var2.o() + 0.5, var2.p() + 0.5, "random.click", 0.3F, var10 > 0 ? 0.6F : 0.5F);
        var1.d(var2, this);
        if (var9 == 1) {
            var1.d(var2.e(), this);
        } else if (var9 == 2) {
            var1.d(var2.f(), this);
        } else if (var9 == 3) {
            var1.d(var2.c(), this);
        } else if (var9 == 4) {
            var1.d(var2.d(), this);
        } else if (var9 == 5 || var9 == 6) {
            var1.d(var2.b(), this);
        } else if (var9 == 0 || var9 == 7) {
            var1.d(var2.a(), this);
        }

        return true;
    }

    @Override
    public void a(ahn var1, cw var2, aju var3, int var4) {
        if ((var4 & 8) > 0) {
            var1.d(var2, this);
            int var5 = var4 & 7;
            if (var5 == 1) {
                var1.d(var2.e(), this);
            } else if (var5 == 2) {
                var1.d(var2.f(), this);
            } else if (var5 == 3) {
                var1.d(var2.c(), this);
            } else if (var5 == 4) {
                var1.d(var2.d(), this);
            } else if (var5 == 5 || var5 == 6) {
                var1.d(var2.b(), this);
            } else if (var5 == 0 || var5 == 7) {
                var1.d(var2.a(), this);
            }
        }

        super.a(var1, var2, var3, var4);
    }

    @Override
    public int b(ahw var1, cw var2, de var3) {
        return (var1.g(var2) & 8) > 0 ? 15 : 0;
    }

    @Override
    public int c(ahw var1, cw var2, de var3) {
        int var4 = var1.g(var2);
        if ((var4 & 8) == 0) {
            return 0;
        } else {
            int var5 = var4 & 7;
            if (var5 == 0 && var3 == de.a) {
                return 15;
            } else if (var5 == 7 && var3 == de.a) {
                return 15;
            } else if (var5 == 6 && var3 == de.b) {
                return 15;
            } else if (var5 == 5 && var3 == de.b) {
                return 15;
            } else if (var5 == 4 && var3 == de.c) {
                return 15;
            } else if (var5 == 3 && var3 == de.d) {
                return 15;
            } else if (var5 == 2 && var3 == de.e) {
                return 15;
            } else {
                return var5 == 1 && var3 == de.f ? 15 : 0;
            }
        }
    }

    @Override
    public boolean e() {
        return true;
    }
}

