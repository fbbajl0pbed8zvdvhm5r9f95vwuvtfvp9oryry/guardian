public abstract class ayw {
    private long c;
    protected ayw a;
    private long d;
    protected long b;

    public static ayw[] a(long var0, ahx var2) {
        boolean var3 = false;
        ayw var4 = new ayv(1L);
        var4 = new ays(2000L, var4);
        var4 = new ayk(1L, var4);
        var4 = new azl(2001L, var4);
        var4 = new ayk(2L, var4);
        var4 = new ayk(50L, var4);
        var4 = new ayk(70L, var4);
        var4 = new azb(2L, var4);
        var4 = new aym(2L, var4);
        var4 = new ayk(3L, var4);
        var4 = new ayh(2L, var4, ayj.a);
        var4 = new ayh(2L, var4, ayj.b);
        var4 = new ayh(3L, var4, ayj.c);
        var4 = new azl(2002L, var4);
        var4 = new azl(2003L, var4);
        var4 = new ayk(4L, var4);
        var4 = new ayl(5L, var4);
        var4 = new ayg(4L, var4);
        var4 = azl.b(1000L, var4, 0);
        byte var5 = 4;
        if (var2 == ahx.d) {
            var5 = 6;
        }

        if (var3) {
            var5 = 4;
        }

        ayw var6 = var4;
        var6 = azl.b(1000L, var6, 0);
        var6 = new azc(100L, var6);
        aze var7 = var4;
        var7 = new ayo(200L, var7, var2);
        if (!var3) {
            var7 = azl.b(1000L, var7, 2);
            var7 = new ayn(1000L, var7);
        }

        ayw var8 = var6;
        var8 = azl.b(1000L, var8, 2);
        var7 = new aza(1000L, var7, var8);
        var6 = azl.b(1000L, var6, 2);
        var6 = azl.b(1000L, var6, var5);
        var6 = new azd(1L, var6);
        var6 = new azg(1000L, var6);
        var7 = new ayz(1001L, var7);

        for (int var9 = 0; var9 < var5; var9++) {
            var7 = new azl(1000 + var9, var7);
            if (var9 == 0) {
                var7 = new ayk(3L, var7);
            }

            if (var9 == 1) {
                var7 = new azf(1000L, var7);
            }
        }

        var7 = new azg(1000L, var7);
        var7 = new aze(100L, var7, var6);
        aze var42 = var7;
        azk var10 = new azk(10L, var7);
        var7.a(var0);
        var10.a(var0);
        return new ayw[]{var7, var10, var42};
    }

    public ayw(long var1) {
        this.b = var1;
        this.b = this.b * (this.b * 6364136223846793005L + 1442695040888963407L);
        this.b += var1;
        this.b = this.b * (this.b * 6364136223846793005L + 1442695040888963407L);
        this.b += var1;
        this.b = this.b * (this.b * 6364136223846793005L + 1442695040888963407L);
        this.b += var1;
    }

    public void a(long var1) {
        this.c = var1;
        if (this.a != null) {
            this.a.a(var1);
        }

        this.c = this.c * (this.c * 6364136223846793005L + 1442695040888963407L);
        this.c = this.c + this.b;
        this.c = this.c * (this.c * 6364136223846793005L + 1442695040888963407L);
        this.c = this.c + this.b;
        this.c = this.c * (this.c * 6364136223846793005L + 1442695040888963407L);
        this.c = this.c + this.b;
    }

    public void a(long var1, long var3) {
        this.d = this.c;
        this.d = this.d * (this.d * 6364136223846793005L + 1442695040888963407L);
        this.d += var1;
        this.d = this.d * (this.d * 6364136223846793005L + 1442695040888963407L);
        this.d += var3;
        this.d = this.d * (this.d * 6364136223846793005L + 1442695040888963407L);
        this.d += var1;
        this.d = this.d * (this.d * 6364136223846793005L + 1442695040888963407L);
        this.d += var3;
    }

    protected int a(int var1) {
        int var2 = (int)((this.d >> 24) % var1);
        if (var2 < 0) {
            var2 += var1;
        }

        this.d = this.d * (this.d * 6364136223846793005L + 1442695040888963407L);
        this.d = this.d + this.c;
        return var2;
    }

    public abstract int[] a(int i, int j, int k, int l);

    protected static boolean a(int var0, int var1) {
        if (var0 == var1) {
            return true;
        }

        if (var0 != aif.aa.az && var0 != aif.ab.az) {
            aif var2 = aif.d(var0);
            aif var3 = aif.d(var1);

            try {
                return var2 != null && var3 != null ? var2.a(var3) : false;
            } catch (Throwable var7) {
                b var5 = b.a(var7, "Comparing biomes");
                j var6 = var5.a("Biomes being compared");
                var6.a("Biome A ID", var0);
                var6.a("Biome B ID", var1);
                var6.a("Biome A", new ayx(var2));
                var6.a("Biome B", new ayy(var3));
                throw new q(var5);
            }
        } else {
            return var1 == aif.aa.az || var1 == aif.ab.az;
        }
    }

    protected static boolean b(int var0) {
        return var0 == aif.o.az || var0 == aif.M.az || var0 == aif.y.az;
    }

    protected int a(int... var1) {
        return var1[this.a(var1.length)];
    }

    protected int b(int var1, int var2, int var3, int var4) {
        if (var2 == var3 && var3 == var4) {
            return var2;
        } else if (var1 == var2 && var1 == var3) {
            return var1;
        } else if (var1 == var2 && var1 == var4) {
            return var1;
        } else if (var1 == var3 && var1 == var4) {
            return var1;
        } else if (var1 == var2 && var3 != var4) {
            return var1;
        } else if (var1 == var3 && var2 != var4) {
            return var1;
        } else if (var1 == var4 && var2 != var3) {
            return var1;
        } else if (var2 == var3 && var1 != var4) {
            return var2;
        } else if (var2 == var4 && var1 != var3) {
            return var2;
        } else {
            return var3 == var4 && var1 != var2 ? var3 : this.a(var1, var2, var3, var4);
        }
    }
}

