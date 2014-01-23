import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Random;

public abstract class awl extends asa {
    private awq e;
    protected Map d = Maps.newHashMap();

    public abstract String a();

    @Override
    protected final void a(ahn var1, int var2, int var3, int var4, int var5, aju[] var6) {
        this.a(var1);
        if (!this.d.containsKey(ahg.a(var2, var3))) {
            this.b.nextInt();

            try {
                if (this.a(var2, var3)) {
                    awu var7 = this.b(var2, var3);
                    this.d.put(ahg.a(var2, var3), var7);
                    this.a(var2, var3, var7);
                }
            } catch (Throwable var10) {
                b var8 = b.a(var10, "Exception preparing structure feature");
                j var9 = var8.a("Feature being prepared");
                var9.a("Is feature chunk", new awm(this, var2, var3));
                var9.a("Chunk location", String.format("%d,%d", var2, var3));
                var9.a("Chunk pos hash", new awn(this, var2, var3));
                var9.a("Structure type", new awo(this));
                throw new q(var8);
            }
        }
    }

    public boolean a(ahn var1, Random var2, int var3, int var4) {
        this.a(var1);
        int var5 = (var3 << 4) + 8;
        int var6 = (var4 << 4) + 8;
        boolean var7 = false;

        for (awu var9 : this.d.values()) {
            if (var9.d() && var9.a().a(var5, var6, var5 + 15, var6 + 15)) {
                var9.a(var1, var2, new atz(var5, var6, var5 + 15, var6 + 15));
                var7 = true;
                this.a(var9.e(), var9.f(), var9);
            }
        }

        return var7;
    }

    public boolean b(cw var1) {
        this.a(this.c);
        return this.c(var1) != null;
    }

    protected awu c(cw var1) {
        for (awu var3 : this.d.values()) {
            if (var3.d() && var3.a().b(var1)) {
                for (awr var5 : var3.b()) {
                    if (var5.c().b(var1)) {
                        return var3;
                    }
                }
            }
        }

        return null;
    }

    public boolean d(cw var1) {
        this.a(this.c);

        for (awu var3 : this.d.values()) {
            if (var3.d()) {
                return var3.a().b(var1);
            }
        }

        return false;
    }

    public cw a(ahn var1, cw var2) {
        this.c = var1;
        this.a(var1);
        this.b.setSeed(var1.I());
        long var3 = this.b.nextLong();
        long var5 = this.b.nextLong();
        long var7 = (var2.n() >> 4) * var3;
        long var9 = (var2.p() >> 4) * var5;
        this.b.setSeed(var7 ^ var9 ^ var1.I());
        this.a(var1, var2.n() >> 4, var2.p() >> 4, 0, 0, null);
        double var11 = Double.MAX_VALUE;
        cw var13 = null;

        for (awu var15 : this.d.values()) {
            if (var15.d()) {
                awr var16 = (awr)var15.b().get(0);
                cw var17 = var16.a();
                double var18 = var17.e(var2);
                if (var18 < var11) {
                    var11 = var18;
                    var13 = var17;
                }
            }
        }

        if (var13 != null) {
            return var13;
        }

        List var20 = this.q_();
        if (var20 != null) {
            cw var21 = null;

            for (cw var23 : var20) {
                double var24 = var23.e(var2);
                if (var24 < var11) {
                    var11 = var24;
                    var21 = var23;
                }
            }

            return var21;
        } else {
            return null;
        }
    }

    protected List q_() {
        return null;
    }

    private void a(ahn var1) {
        if (this.e == null) {
            this.e = (awq)var1.a(awq.class, this.a());
            if (this.e == null) {
                this.e = new awq(this.a());
                var1.a(this.a(), this.e);
            } else {
                ea var2 = this.e.a();

                for (String var4 : var2.c()) {
                    ep var5 = var2.a(var4);
                    if (var5.a() == 10) {
                        ea var6 = (ea)var5;
                        if (var6.c("ChunkX") && var6.c("ChunkZ")) {
                            int var7 = var6.f("ChunkX");
                            int var8 = var6.f("ChunkZ");
                            awu var9 = awp.a(var6, var1);
                            this.d.put(ahg.a(var7, var8), var9);
                        }
                    }
                }
            }
        }
    }

    private void a(int var1, int var2, awu var3) {
        this.e.a(var3.a(var1, var2), var1, var2);
        this.e.c();
    }

    protected abstract boolean a(int i, int j);

    protected abstract awu b(int i, int j);
}

