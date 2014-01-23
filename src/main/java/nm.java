import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class nm extends ahn {
    private static final Logger a = LogManager.getLogger();
    private final MinecraftServer H;
    private final ng I;
    private final nj J;
    private final Set K = Sets.newHashSet();
    private final TreeSet L = new TreeSet();
    private final Map M = Maps.newHashMap();
    public nl b;
    public boolean c;
    private boolean N;
    private int O;
    private final aia P;
    private final ahz Q = new ahz();
    protected final wa d = new wa(this);
    private no[] R = new no[]{new no(null), new no(null)};
    private int S;
    private static final qo[] T = new qo[]{
        new qo(adp.y, 0, 1, 3, 10),
        new qo(adm.a(ajz.f), 0, 1, 3, 10),
        new qo(adm.a(ajz.r), 0, 1, 3, 10),
        new qo(adp.t, 0, 1, 1, 3),
        new qo(adp.p, 0, 1, 1, 5),
        new qo(adp.s, 0, 1, 1, 3),
        new qo(adp.o, 0, 1, 1, 5),
        new qo(adp.e, 0, 2, 3, 5),
        new qo(adp.P, 0, 2, 3, 3),
        new qo(adm.a(ajz.s), 0, 1, 3, 10)
    };
    private List U = Lists.newArrayList();

    public nm(MinecraftServer var1, bal var2, bab var3, int var4, pz var5) {
        super(var2, var3, arr.a(var4), var5, false);
        this.H = var1;
        this.I = new ng(this);
        this.J = new nj(this);
        this.s.a(this);
        this.u = this.k();
        this.P = new aia(this);
        this.B();
        this.C();
    }

    @Override
    public ahn b() {
        this.y = new bba(this.v);
        String var1 = wb.a(this.s);
        wb var2 = (wb)this.y.a(wb.class, var1);
        if (var2 == null) {
            this.z = new wb(this);
            this.y.a(var1, this.z);
        } else {
            this.z = var2;
            this.z.a(this);
        }

        this.B = new mi(this.H);
        bbn var3 = (bbn)this.y.a(bbn.class, "scoreboard");
        if (var3 == null) {
            var3 = new bbn();
            this.y.a("scoreboard", var3);
        }

        var3.a(this.B);
        ((mi)this.B).a(var3);
        return this;
    }

    @Override
    public void c() {
        super.c();
        if (this.O().t() && this.aa() != qs.d) {
            this.O().a(qs.d);
        }

        this.s.n().b();
        if (this.f()) {
            if (this.P().b("doDaylightCycle")) {
                long var1 = this.w.g() + 24000L;
                this.w.c(var1 - var1 % 24000L);
            }

            this.e();
        }

        this.A.a("mobSpawner");
        if (this.P().b("doMobSpawning")) {
            this.Q.a(this, this.E, this.F, this.w.f() % 400L == 0L);
        }

        this.A.c("chunkSource");
        this.u.d();
        int var3 = this.a(1.0F);
        if (var3 != this.ab()) {
            this.b(var3);
        }

        this.w.b(this.w.f() + 1L);
        if (this.P().b("doDaylightCycle")) {
            this.w.c(this.w.g() + 1L);
        }

        this.A.c("tickPending");
        this.a(false);
        this.A.c("tickBlocks");
        this.h();
        this.A.c("chunkMap");
        this.J.b();
        this.A.c("village");
        this.z.a();
        this.d.a();
        this.A.c("portalForcer");
        this.P.a(this.J());
        this.A.b();
        this.ag();
    }

    public aii a(st var1, cw var2) {
        List var3 = this.M().a(var1, var2);
        return var3 != null && !var3.isEmpty() ? (aii)qm.a(this.r, var3) : null;
    }

    @Override
    public void d() {
        this.N = !this.i.isEmpty();

        for (zh var2 : this.i) {
            if (!var2.bp()) {
                this.N = false;
                break;
            }
        }
    }

    protected void e() {
        this.N = false;

        for (zh var2 : this.i) {
            if (var2.bp()) {
                var2.a(false, false, true);
            }
        }

        this.af();
    }

    private void af() {
        this.w.g(0);
        this.w.b(false);
        this.w.f(0);
        this.w.a(false);
    }

    public boolean f() {
        if (this.N && !this.C) {
            for (zh var2 : this.i) {
                if (!var2.bM()) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void g() {
        if (this.w.d() <= 0) {
            this.w.b(64);
        }

        int var1 = this.w.c();
        int var2 = this.w.e();
        int var3 = 0;

        while (this.b(new cw(var1, 0, var2)).o() == ayc.a) {
            var1 += this.r.nextInt(8) - this.r.nextInt(8);
            var2 += this.r.nextInt(8) - this.r.nextInt(8);
            if (++var3 == 10000) {
                break;
            }
        }

        this.w.a(var1);
        this.w.c(var2);
    }

    @Override
    protected void h() {
        super.h();
        int var1 = 0;
        int var2 = 0;

        for (ahg var4 : this.D) {
            int var5 = var4.a * 16;
            int var6 = var4.b * 16;
            this.A.a("getChunk");
            aqz var7 = this.b(var4.a, var4.b);
            this.a(var5, var6, var7);
            this.A.c("tickChunk");
            var7.b(false);
            this.A.c("thunder");
            if (this.r.nextInt(100000) == 0 && this.R() && this.Q()) {
                this.l = this.l * 3 + 1013904223;
                int var8 = this.l >> 2;
                cw var9 = this.p(new cw(var5 + (var8 & 15), 0, var6 + (var8 >> 8 & 15)));
                if (this.B(var9)) {
                    this.c(new xg(this, var9.n(), var9.o(), var9.p()));
                }
            }

            this.A.c("iceandsnow");
            if (this.r.nextInt(16) == 0) {
                this.l = this.l * 3 + 1013904223;
                int var18 = this.l >> 2;
                cw var20 = this.p(new cw(var5 + (var18 & 15), 0, var6 + (var18 >> 8 & 15)));
                cw var10 = var20.b();
                if (this.v(var10)) {
                    this.b(var10, ajz.aD);
                }

                if (this.R() && this.e(var20, true)) {
                    this.b(var20, ajz.aC);
                }

                if (this.R() && this.a(var10).e()) {
                    this.c(var10).k(this, var10);
                }
            }

            this.A.c("tickBlocks");

            for (arc var11 : var7.h()) {
                if (var11 != null && var11.b()) {
                    for (int var12 = 0; var12 < 3; var12++) {
                        this.l = this.l * 3 + 1013904223;
                        int var13 = this.l >> 2;
                        int var14 = var13 & 15;
                        int var15 = var13 >> 8 & 15;
                        int var16 = var13 >> 16 & 15;
                        var2++;
                        aju var17 = var11.a(var14, var16, var15);
                        if (var17.u()) {
                            var1++;
                            var17.b(this, new cw(var14 + var5, var16 + var11.d(), var15 + var6), this.r);
                        }
                    }
                }
            }

            this.A.b();
        }
    }

    @Override
    public boolean a(cw var1, aju var2) {
        aid var3 = new aid(var1, var2);
        return this.U.contains(var3);
    }

    @Override
    public void a(cw var1, aju var2, int var3) {
        this.a(var1, var2, var3, 0);
    }

    @Override
    public void a(cw var1, aju var2, int var3, int var4) {
        aid var5 = new aid(var1, var2);
        byte var6 = 0;
        if (this.e && var2.o() != ayc.a) {
            if (var2.L()) {
                var6 = 8;
                if (this.a(var5.a.a(-var6, -var6, -var6), var5.a.a(var6, var6, var6))) {
                    aju var7 = this.c(var5.a);
                    if (var7.o() != ayc.a && var7 == var5.a()) {
                        var7.b(this, var5.a, this.r);
                    }
                }

                return;
            }

            var3 = 1;
        }

        if (this.a(var1.a(-var6, -var6, -var6), var1.a(var6, var6, var6))) {
            if (var2.o() != ayc.a) {
                var5.a(var3 + this.w.f());
                var5.a(var4);
            }

            if (!this.K.contains(var5)) {
                this.K.add(var5);
                this.L.add(var5);
            }
        }
    }

    @Override
    public void b(cw var1, aju var2, int var3, int var4) {
        aid var5 = new aid(var1, var2);
        var5.a(var4);
        if (var2.o() != ayc.a) {
            var5.a(var3 + this.w.f());
        }

        if (!this.K.contains(var5)) {
            this.K.add(var5);
            this.L.add(var5);
        }
    }

    @Override
    public void i() {
        if (this.i.isEmpty()) {
            if (this.O++ >= 1200) {
                return;
            }
        } else {
            this.j();
        }

        super.i();
    }

    public void j() {
        this.O = 0;
    }

    @Override
    public boolean a(boolean var1) {
        int var2 = this.L.size();
        if (var2 != this.K.size()) {
            throw new IllegalStateException("TickNextTick list out of synch");
        }

        if (var2 > 1000) {
            var2 = 1000;
        }

        this.A.a("cleaning");

        for (int var3 = 0; var3 < var2; var3++) {
            aid var4 = (aid)this.L.first();
            if (!var1 && var4.b > this.w.f()) {
                break;
            }

            this.L.remove(var4);
            this.K.remove(var4);
            this.U.add(var4);
        }

        this.A.b();
        this.A.a("ticking");
        Iterator var14 = this.U.iterator();

        while (var14.hasNext()) {
            aid var15 = (aid)var14.next();
            var14.remove();
            byte var5 = 0;
            if (this.a(var15.a.a(-var5, -var5, -var5), var15.a.a(var5, var5, var5))) {
                aju var6 = this.c(var15.a);
                if (var6.o() != ayc.a && aju.a(var6, var15.a())) {
                    try {
                        var6.b(this, var15.a, this.r);
                    } catch (Throwable var13) {
                        b var8 = b.a(var13, "Exception while ticking a block");
                        j var9 = var8.a("Block being ticked");

                        int var10;
                        try {
                            var10 = this.g(var15.a);
                        } catch (Throwable var12) {
                            var10 = -1;
                        }

                        j.a(var9, var15.a, var6, var10);
                        throw new q(var8);
                    }
                }
            } else {
                this.a(var15.a, var15.a(), 0);
            }
        }

        this.A.b();
        this.U.clear();
        return !this.L.isEmpty();
    }

    @Override
    public List a(aqz var1, boolean var2) {
        ahg var3 = var1.j();
        int var4 = (var3.a << 4) - 2;
        int var5 = var4 + 16 + 2;
        int var6 = (var3.b << 4) - 2;
        int var7 = var6 + 16 + 2;
        return this.a(new atz(var4, 0, var6, var5, 256, var7), var2);
    }

    @Override
    public List a(atz var1, boolean var2) {
        ArrayList var3 = null;

        for (int var4 = 0; var4 < 2; var4++) {
            Iterator var5;
            if (var4 == 0) {
                var5 = this.L.iterator();
            } else {
                var5 = this.U.iterator();
                if (!this.U.isEmpty()) {
                    a.debug("toBeTicked = " + this.U.size());
                }
            }

            while (var5.hasNext()) {
                aid var6 = (aid)var5.next();
                cw var7 = var6.a;
                if (var7.n() >= var1.a && var7.n() < var1.d && var7.p() >= var1.c && var7.p() < var1.f) {
                    if (var2) {
                        this.K.remove(var6);
                        var5.remove();
                    }

                    if (var3 == null) {
                        var3 = Lists.newArrayList();
                    }

                    var3.add(var6);
                }
            }
        }

        return var3;
    }

    @Override
    public void a(ru var1, boolean var2) {
        if (!this.H.Y() && (var1 instanceof we || var1 instanceof wt)) {
            var1.E();
        }

        if (!this.H.Z() && var1 instanceof yv) {
            var1.E();
        }

        super.a(var1, var2);
    }

    @Override
    protected aqw k() {
        arf var1 = this.v.a(this.s);
        this.b = new nl(this, var1, this.s.c());
        return this.b;
    }

    public List a(int var1, int var2, int var3, int var4, int var5, int var6) {
        ArrayList var7 = Lists.newArrayList();

        for (int var8 = 0; var8 < this.h.size(); var8++) {
            app var9 = (app)this.h.get(var8);
            cw var10 = var9.w();
            if (var10.n() >= var1 && var10.o() >= var2 && var10.p() >= var3 && var10.n() < var4 && var10.o() < var5 && var10.p() < var6) {
                var7.add(var9);
            }
        }

        return var7;
    }

    @Override
    public boolean a(zh var1, cw var2) {
        return !this.H.a(this, var2, var1);
    }

    @Override
    public void a(ahu var1) {
        if (!this.w.w()) {
            try {
                this.b(var1);
                super.a(var1);
            } catch (Throwable var6) {
                b var3 = b.a(var6, "Exception initializing level");

                try {
                    this.a(var3);
                } catch (Throwable var5) {
                }

                throw new q(var3);
            }

            this.w.d(true);
        }
    }

    private void b(ahu var1) {
        if (!this.s.e()) {
            this.w.a(cw.a.b(this.s.i()));
        } else {
            this.x = true;
            aim var2 = this.s.n();
            List var3 = var2.a();
            Random var4 = new Random(this.I());
            cw var5 = var2.a(0, 0, 256, var3, var4);
            int var6 = 0;
            int var7 = this.s.i();
            int var8 = 0;
            if (var5 != null) {
                var6 = var5.n();
                var8 = var5.p();
            } else {
                a.warn("Unable to find spawn biome");
            }

            int var9 = 0;

            while (!this.s.a(var6, var8)) {
                var6 += var4.nextInt(64) - var4.nextInt(64);
                var8 += var4.nextInt(64) - var4.nextInt(64);
                if (++var9 == 1000) {
                    break;
                }
            }

            this.w.a(new cw(var6, var7, var8));
            this.x = false;
            if (var1.c()) {
                this.l();
            }
        }
    }

    protected void l() {
        ask var1 = new ask(T, 10);

        for (int var2 = 0; var2 < 10; var2++) {
            int var3 = this.w.c() + this.r.nextInt(6) - this.r.nextInt(6);
            int var4 = this.w.e() + this.r.nextInt(6) - this.r.nextInt(6);
            cw var5 = this.q(new cw(var3, 0, var4)).a();
            if (var1.a(this, this.r, var5)) {
                break;
            }
        }
    }

    public cw m() {
        return this.s.h();
    }

    public void a(boolean var1, qb var2) {
        if (this.u.e()) {
            if (var2 != null) {
                var2.a("Saving level");
            }

            this.a();
            if (var2 != null) {
                var2.c("Saving chunks");
            }

            this.u.a(var1, var2);

            for (aqz var5 : this.b.a()) {
                if (!this.J.a(var5.a, var5.b)) {
                    this.b.b(var5.a, var5.b);
                }
            }
        }
    }

    public void n() {
        if (this.u.e()) {
            this.u.c();
        }
    }

    protected void a() {
        this.H();
        this.v.a(this.w, this.H.ag().q());
        this.y.a();
    }

    @Override
    protected void a(ru var1) {
        super.a(var1);
        this.k.a(var1.A(), var1);
        this.M.put(var1.aB(), var1);
        ru[] var2 = var1.au();
        if (var2 != null) {
            for (int var3 = 0; var3 < var2.length; var3++) {
                this.k.a(var2[var3].A(), var2[var3]);
            }
        }
    }

    @Override
    protected void b(ru var1) {
        super.b(var1);
        this.k.d(var1.A());
        this.M.remove(var1.aB());
        ru[] var2 = var1.au();
        if (var2 != null) {
            for (int var3 = 0; var3 < var2.length; var3++) {
                this.k.d(var2[var3].A());
            }
        }
    }

    @Override
    public boolean c(ru var1) {
        if (super.c(var1)) {
            this.H.ag().a(var1.s, var1.t, var1.u, 512.0, this.s.r(), new gl(var1));
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void a(ru var1, byte var2) {
        this.s().b(var1, new hh(var1, var2));
    }

    @Override
    public ahi a(ru var1, double var2, double var4, double var6, float var8, boolean var9, boolean var10) {
        ahi var11 = new ahi(this, var1, var2, var4, var6, var8, var9, var10);
        var11.a();
        var11.a(false);
        if (!var10) {
            var11.d();
        }

        for (zh var13 : this.i) {
            if (var13.e(var2, var4, var6) < 4096.0) {
                ((np)var13).a.a(new hi(var2, var4, var6, var8, var11.e(), (bbg)var11.b().get(var13)));
            }
        }

        return var11;
    }

    @Override
    public void c(cw var1, aju var2, int var3, int var4) {
        ahe var5 = new ahe(var1, var2, var3, var4);

        for (ahe var7 : this.R[this.S]) {
            if (var7.equals(var5)) {
                return;
            }
        }

        this.R[this.S].add(var5);
    }

    private void ag() {
        while (!this.R[this.S].isEmpty()) {
            int var1 = this.S;
            this.S ^= 1;

            for (ahe var3 : this.R[var1]) {
                if (this.a(var3)) {
                    this.H.ag().a(var3.a().n(), var3.a().o(), var3.a().p(), 64.0, this.s.r(), new gt(var3.a(), var3.d(), var3.b(), var3.c()));
                }
            }

            this.R[var1].clear();
        }
    }

    private boolean a(ahe var1) {
        aju var2 = this.c(var1.a());
        return var2 == var1.d() ? var2.a(this, var1.a(), var1.b(), var1.c()) : false;
    }

    public void o() {
        this.v.a();
    }

    @Override
    protected void p() {
        boolean var1 = this.R();
        super.p();
        if (this.n != this.o) {
            this.H.ag().a(new hj(7, this.o), this.s.r());
        }

        if (this.p != this.q) {
            this.H.ag().a(new hj(8, this.q), this.s.r());
        }

        if (var1 != this.R()) {
            if (var1) {
                this.H.ag().a(new hj(2, 0.0F));
            } else {
                this.H.ag().a(new hj(1, 0.0F));
            }

            this.H.ag().a(new hj(7, this.o));
            this.H.ag().a(new hj(8, this.q));
        }
    }

    @Override
    protected int q() {
        return this.H.ag().o();
    }

    public MinecraftServer r() {
        return this.H;
    }

    public ng s() {
        return this.I;
    }

    public nj t() {
        return this.J;
    }

    public aia u() {
        return this.P;
    }

    public void a(String var1, double var2, double var4, double var6, int var8, double var9, double var11, double var13, double var15) {
        hp var17 = new hp(var1, (float)var2, (float)var4, (float)var6, (float)var9, (float)var11, (float)var13, (float)var15, var8);

        for (int var18 = 0; var18 < this.i.size(); var18++) {
            np var19 = (np)this.i.get(var18);
            cw var20 = var19.e_();
            double var21 = var20.c(var2, var4, var6);
            if (var21 <= 256.0) {
                var19.a.a(var17);
            }
        }
    }

    public ru a(UUID var1) {
        return (ru)this.M.get(var1);
    }
}

