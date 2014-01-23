import com.google.common.collect.Sets;
import java.util.Random;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bmw extends ahn {
    private bms a;
    private bmu b;
    private final Set c = Sets.newHashSet();
    private final Set d = Sets.newHashSet();
    private final bby H = bby.B();
    private final Set I = Sets.newHashSet();

    public bmw(bms var1, ahu var2, int var3, qs var4, pz var5) {
        super(new bax(), new bab(var2, "MpServer"), arr.a(var3), var5, true);
        this.a = var1;
        this.O().a(var4);
        this.A(new cw(8, 64, 8));
        this.s.a(this);
        this.u = this.k();
        this.y = new baz();
        this.B();
        this.C();
    }

    @Override
    public void c() {
        super.c();
        this.a(this.J() + 1L);
        if (this.P().b("doDaylightCycle")) {
            this.b(this.K() + 1L);
        }

        this.A.a("reEntryProcessing");

        for (int var1 = 0; var1 < 10 && !this.d.isEmpty(); var1++) {
            ru var2 = (ru)this.d.iterator().next();
            this.d.remove(var2);
            if (!this.f.contains(var2)) {
                this.d(var2);
            }
        }

        this.A.c("connection");
        this.a.a();
        this.A.c("chunkCache");
        this.b.d();
        this.A.c("blocks");
        this.h();
        this.A.b();
    }

    public void a(int var1, int var2, int var3, int var4, int var5, int var6) {
    }

    @Override
    protected aqw k() {
        this.b = new bmu(this);
        return this.b;
    }

    @Override
    protected void h() {
        super.h();
        this.I.retainAll(this.D);
        if (this.I.size() == this.D.size()) {
            this.I.clear();
        }

        int var1 = 0;

        for (ahg var3 : this.D) {
            if (!this.I.contains(var3)) {
                int var4 = var3.a * 16;
                int var5 = var3.b * 16;
                this.A.a("getChunk");
                aqz var6 = this.b(var3.a, var3.b);
                this.a(var4, var5, var6);
                this.A.b();
                this.I.add(var3);
                if (++var1 >= 10) {
                    return;
                }
            }
        }
    }

    public void a(int var1, int var2, boolean var3) {
        if (var3) {
            this.b.c(var1, var2);
        } else {
            this.b.b(var1, var2);
        }

        if (!var3) {
            this.b(var1 * 16, 0, var2 * 16, var1 * 16 + 15, 256, var2 * 16 + 15);
        }
    }

    @Override
    public boolean d(ru var1) {
        boolean var2 = super.d(var1);
        this.c.add(var1);
        if (!var2) {
            this.d.add(var1);
        } else if (var1 instanceof xk) {
            this.H.X().a(new byb((xk)var1));
        }

        return var2;
    }

    @Override
    public void e(ru var1) {
        super.e(var1);
        this.c.remove(var1);
    }

    @Override
    protected void a(ru var1) {
        super.a(var1);
        if (this.d.contains(var1)) {
            this.d.remove(var1);
        }
    }

    @Override
    protected void b(ru var1) {
        super.b(var1);
        boolean var2 = false;
        if (this.c.contains(var1)) {
            if (var1.aa()) {
                this.d.add(var1);
                var2 = true;
            } else {
                this.c.remove(var1);
            }
        }

        if (bte.a.a(var1).a() && !var2) {
            this.H.g.b();
        }
    }

    public void a(int var1, ru var2) {
        ru var3 = this.a(var1);
        if (var3 != null) {
            this.e(var3);
        }

        this.c.add(var2);
        var2.d(var1);
        if (!this.d(var2)) {
            this.d.add(var2);
        }

        this.k.a(var1, var2);
        if (bte.a.a(var2).a()) {
            this.H.g.b();
        }
    }

    @Override
    public ru a(int var1) {
        return var1 == this.H.h.A() ? this.H.h : super.a(var1);
    }

    public ru d(int var1) {
        ru var2 = (ru)this.k.d(var1);
        if (var2 != null) {
            this.c.remove(var2);
            this.e(var2);
        }

        return var2;
    }

    public boolean b(cw var1, aju var2, int var3) {
        int var4 = var1.n();
        int var5 = var1.o();
        int var6 = var1.p();
        this.a(var4, var5, var6, var4, var5, var6);
        return super.d(var1, var2, var3, 3);
    }

    @Override
    public void G() {
        this.a.b().a(new gc("Quitting"));
    }

    @Override
    protected void p() {
    }

    @Override
    protected int q() {
        return this.H.u.c;
    }

    public void b(int var1, int var2, int var3) {
        byte var4 = 16;
        Random var5 = new Random();

        for (int var6 = 0; var6 < 1000; var6++) {
            int var7 = var1 + this.r.nextInt(var4) - this.r.nextInt(var4);
            int var8 = var2 + this.r.nextInt(var4) - this.r.nextInt(var4);
            int var9 = var3 + this.r.nextInt(var4) - this.r.nextInt(var4);
            cw var10 = new cw(var7, var8, var9);
            this.c(var10).a(this, var10, var5);
        }
    }

    public void a() {
        this.f.removeAll(this.g);

        for (int var1 = 0; var1 < this.g.size(); var1++) {
            ru var2 = (ru)this.g.get(var1);
            int var3 = var2.ah;
            int var4 = var2.aj;
            if (var2.ag && this.a(var3, var4)) {
                this.b(var3, var4).b(var2);
            }
        }

        for (int var5 = 0; var5 < this.g.size(); var5++) {
            this.b((ru)this.g.get(var5));
        }

        this.g.clear();

        for (int var6 = 0; var6 < this.f.size(); var6++) {
            ru var7 = (ru)this.f.get(var6);
            if (var7.m != null) {
                if (!var7.m.K && var7.m.l == var7) {
                    continue;
                }

                var7.m.l = null;
                var7.m = null;
            }

            if (var7.K) {
                int var8 = var7.ah;
                int var9 = var7.aj;
                if (var7.ag && this.a(var8, var9)) {
                    this.b(var8, var9).b(var7);
                }

                this.f.remove(var6--);
                this.b(var7);
            }
        }
    }

    @Override
    public j a(b var1) {
        j var2 = super.a(var1);
        var2.a("Forced entities", new bmx(this));
        var2.a("Retry entities", new bmy(this));
        var2.a("Server brand", new bmz(this));
        var2.a("Server type", new bna(this));
        return var2;
    }

    public void a(cw var1, String var2, float var3, float var4, boolean var5) {
        this.a(var1.n() + 0.5, var1.o() + 0.5, var1.p() + 0.5, var2, var3, var4, var5);
    }

    @Override
    public void a(double var1, double var3, double var5, String var7, float var8, float var9, boolean var10) {
        double var11 = this.H.i.e(var1, var3, var5);
        byd var13 = new byd(new bwp(var7), var8, var9, (float)var1, (float)var3, (float)var5);
        if (var10 && var11 > 100.0) {
            double var14 = Math.sqrt(var11) / 40.0;
            this.H.X().a(var13, (int)(var14 * 20.0));
        } else {
            this.H.X().a(var13);
        }
    }

    @Override
    public void a(double var1, double var3, double var5, double var7, double var9, double var11, ea var13) {
        this.H.k.a(new bnt(this, var1, var3, var5, var7, var9, var11, this.H.k, var13));
    }

    public void a(bbm var1) {
        this.B = var1;
    }

    @Override
    public void b(long var1) {
        if (var1 < 0L) {
            var1 = -var1;
            this.P().b("doDaylightCycle", "false");
        } else {
            this.P().b("doDaylightCycle", "true");
        }

        super.b(var1);
    }
}

