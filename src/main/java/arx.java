import com.google.common.collect.Lists;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class arx implements aqw {
    private ahn a;
    private Random b;
    private final aju[] c = new aju[256];
    private final byte[] d = new byte[256];
    private final atv e;
    private final List f = Lists.newArrayList();
    private final boolean g;
    private final boolean h;
    private ata i;
    private ata j;

    public arx(ahn var1, long var2, boolean var4, String var5) {
        this.a = var1;
        this.b = new Random(var2);
        this.e = atv.a(var5);
        if (var4) {
            Map var6 = this.e.b();
            if (var6.containsKey("village")) {
                Map var7 = (Map)var6.get("village");
                if (!var7.containsKey("size")) {
                    var7.put("size", "1");
                }

                this.f.add(new awv(var7));
            }

            if (var6.containsKey("biome_1")) {
                this.f.add(new avf((Map)var6.get("biome_1")));
            }

            if (var6.containsKey("mineshaft")) {
                this.f.add(new aub((Map)var6.get("mineshaft")));
            }

            if (var6.containsKey("stronghold")) {
                this.f.add(new avo((Map)var6.get("stronghold")));
            }
        }

        this.g = this.e.b().containsKey("decoration");
        if (this.e.b().containsKey("lake")) {
            this.i = new ata(ajz.j);
        }

        if (this.e.b().containsKey("lava_lake")) {
            this.j = new ata(ajz.l);
        }

        this.h = this.e.b().containsKey("dungeon");

        for (atw var10 : this.e.c()) {
            for (int var8 = var10.d(); var8 < var10.d() + var10.a(); var8++) {
                this.c[var8] = var10.b();
                this.d[var8] = (byte)var10.c();
            }
        }
    }

    @Override
    public aqz c(int var1, int var2) {
        return this.d(var1, var2);
    }

    @Override
    public aqz d(int var1, int var2) {
        aqz var3 = new aqz(this.a, var1, var2);

        for (int var4 = 0; var4 < this.c.length; var4++) {
            aju var5 = this.c[var4];
            if (var5 != null) {
                int var6 = var4 >> 4;
                arc var7 = var3.h()[var6];
                if (var7 == null) {
                    var7 = new arc(var4, !this.a.s.p());
                    var3.h()[var6] = var7;
                }

                for (int var8 = 0; var8 < 16; var8++) {
                    for (int var9 = 0; var9 < 16; var9++) {
                        var7.a(var8, var4 & 15, var9, var5);
                        var7.a(var8, var4 & 15, var9, this.d[var4]);
                    }
                }
            }
        }

        var3.b();
        aif[] var10 = this.a.v().b(null, var1 * 16, var2 * 16, 16, 16);
        byte[] var11 = var3.k();

        for (int var12 = 0; var12 < var11.length; var12++) {
            var11[var12] = (byte)var10[var12].az;
        }

        for (awl var14 : this.f) {
            var14.a(this, this.a, var1, var2, null);
        }

        var3.b();
        return var3;
    }

    @Override
    public boolean a(int var1, int var2) {
        return true;
    }

    @Override
    public void a(aqw var1, int var2, int var3) {
        int var4 = var2 * 16;
        int var5 = var3 * 16;
        cw var6 = new cw(var4, 0, var5);
        aif var7 = this.a.a(new cw(var4 + 16, 0, var5 + 16));
        boolean var8 = false;
        this.b.setSeed(this.a.I());
        long var9 = this.b.nextLong() / 2L * 2L + 1L;
        long var11 = this.b.nextLong() / 2L * 2L + 1L;
        this.b.setSeed(var2 * var9 + var3 * var11 ^ this.a.I());

        for (awl var14 : this.f) {
            boolean var15 = var14.a(this.a, this.b, var2, var3);
            if (var14 instanceof awv) {
                var8 |= var15;
            }
        }

        if (this.i != null && !var8 && this.b.nextInt(4) == 0) {
            this.i.a(this.a, this.b, var6.a(this.b.nextInt(16) + 8, this.b.nextInt(256), this.b.nextInt(16) + 8));
        }

        if (this.j != null && !var8 && this.b.nextInt(8) == 0) {
            cw var16 = var6.a(this.b.nextInt(16) + 8, this.b.nextInt(this.b.nextInt(248) + 8), this.b.nextInt(16) + 8);
            if (var16.o() < 63 || this.b.nextInt(10) == 0) {
                this.j.a(this.a, this.b, var16);
            }
        }

        if (this.h) {
            for (int var17 = 0; var17 < 8; var17++) {
                new atg().a(this.a, this.b, var6.a(this.b.nextInt(16) + 8, this.b.nextInt(256), this.b.nextInt(16) + 8));
            }
        }

        if (this.g) {
            var7.a(this.a, this.b, new cw(var4, 0, var5));
        }
    }

    @Override
    public boolean a(boolean var1, qb var2) {
        return true;
    }

    @Override
    public void c() {
    }

    @Override
    public boolean d() {
        return false;
    }

    @Override
    public boolean e() {
        return true;
    }

    @Override
    public String f() {
        return "FlatLevelSource";
    }

    @Override
    public List a(st var1, cw var2) {
        aif var3 = this.a.a(var2);
        return var3.a(var1);
    }

    @Override
    public cw a(ahn var1, String var2, cw var3) {
        if ("Stronghold".equals(var2)) {
            for (awl var5 : this.f) {
                if (var5 instanceof avo) {
                    return var5.a(var1, var3);
                }
            }
        }

        return null;
    }

    @Override
    public int g() {
        return 0;
    }

    @Override
    public void e(int var1, int var2) {
        for (awl var4 : this.f) {
            var4.a(this, this.a, var1, var2, null);
        }
    }

    @Override
    public aqz a(cw var1) {
        return this.d(var1.n() >> 4, var1.p() >> 4);
    }
}

