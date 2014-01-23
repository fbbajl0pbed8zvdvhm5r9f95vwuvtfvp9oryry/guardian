import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.authlib.GameProfile;
import java.io.File;
import java.net.SocketAddress;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class mg {
    private static final Logger d = LogManager.getLogger();
    private static final SimpleDateFormat e = new SimpleDateFormat("yyyy-MM-dd 'at' HH:mm:ss z");
    private final MinecraftServer f;
    public final List a = Lists.newArrayList();
    public final Map b = Maps.newHashMap();
    private final lc g = new lc(new File("banned-players.txt"));
    private final lc h = new lc(new File("banned-ips.txt"));
    private final Set i = Sets.newHashSet();
    private final Set j = Sets.newHashSet();
    private final Map k = Maps.newHashMap();
    private bay l;
    private boolean m;
    protected int c;
    private int n;
    private ahv o;
    private boolean p;
    private int q;

    public mg(MinecraftServer var1) {
        this.f = var1;
        this.g.a(false);
        this.h.a(false);
        this.c = 8;
    }

    public void a(fa var1, np var2) {
        ea var3 = this.a(var2);
        var2.a(this.f.a(var2.ap));
        var2.c.a((nm)var2.o);
        String var4 = "local";
        if (var1.b() != null) {
            var4 = var1.b().toString();
        }

        d.info(var2.b_() + "[" + var4 + "] logged in with entity id " + var2.A() + " at (" + var2.s + ", " + var2.t + ", " + var2.u + ")");
        nm var5 = this.f.a(var2.ap);
        bab var6 = var5.O();
        cw var7 = var5.L();
        this.a(var2, null, var5);
        oa var8 = new oa(this.f, var1, var2);
        var8.a(new hr(var2.A(), var2.c.b(), var6.t(), var5.s.r(), var5.aa(), this.l(), var6.u()));
        var8.a(new hf("MC|Brand", this.p().getServerModName().getBytes(Charsets.UTF_8)));
        var8.a(new gv(var6.y(), var6.z()));
        var8.a(new iu(var7));
        var8.a(new hy(var2.bE));
        var8.a(new ij(var2.bm.c));
        var2.z().d();
        var2.z().b(var2);
        this.a((mi)var5.Y(), var2);
        this.f.av();
        gd var9 = new gd("multiplayer.player.joined", var2.c_());
        var9.b().a(a.o);
        this.a(var9);
        this.c(var2);
        var8.a(var2.s, var2.t, var2.u, var2.y, var2.z);
        this.b(var2, var5);
        if (this.f.U().length() > 0) {
            var2.a(this.f.U());
        }

        for (rq var11 : var2.aS()) {
            var8.a(new jb(var2.A(), var11));
        }

        var2.f();
        if (var3 != null && var3.b("Riding", 10)) {
            ru var12 = sc.a(var3.m("Riding"), var5);
            if (var12 != null) {
                var12.n = true;
                var5.d(var12);
                var2.a(var12);
                var12.n = false;
            }
        }
    }

    protected void a(mi var1, np var2) {
        HashSet var3 = Sets.newHashSet();

        for (bbi var5 : var1.g()) {
            var2.a.a(new is(var5, 0));
        }

        for (int var9 = 0; var9 < 3; var9++) {
            bbh var10 = var1.a(var9);
            if (var10 != null && !var3.contains(var10)) {
                for (gf var8 : var1.d(var10)) {
                    var2.a.a(var8);
                }

                var3.add(var10);
            }
        }
    }

    public void a(nm[] var1) {
        this.l = var1[0].N().e();
    }

    public void a(np var1, nm var2) {
        nm var3 = var1.u();
        if (var2 != null) {
            var2.t().c(var1);
        }

        var3.t().a(var1);
        var3.b.c((int)var1.s >> 4, (int)var1.u >> 4);
    }

    public int a() {
        return nj.b(this.o());
    }

    public ea a(np var1) {
        ea var2 = this.f.b[0].O().i();
        ea var3;
        if (var1.b_().equals(this.f.L()) && var2 != null) {
            var1.f(var2);
            var3 = var2;
            d.debug("loading single player");
        } else {
            var3 = this.l.b(var1);
        }

        return var3;
    }

    protected void b(np var1) {
        this.l.a(var1);
        ox var2 = (ox)this.k.get(var1.b_());
        if (var2 != null) {
            var2.b();
        }
    }

    public void c(np var1) {
        this.a(new ic(var1.b_(), true, 1000));
        this.a.add(var1);
        this.b.put(var1.aB(), var1);
        nm var2 = this.f.a(var1.ap);
        var2.d(var1);
        this.a(var1, null);

        for (int var3 = 0; var3 < this.a.size(); var3++) {
            np var4 = (np)this.a.get(var3);
            var1.a.a(new ic(var4.b_(), true, var4.h));
        }
    }

    public void d(np var1) {
        var1.u().t().d(var1);
    }

    public void e(np var1) {
        var1.a(pg.f);
        this.b(var1);
        nm var2 = var1.u();
        if (var1.m != null) {
            var2.f(var1.m);
            d.debug("removing player mount");
        }

        var2.e(var1);
        var2.t().c(var1);
        this.a.remove(var1);
        this.b.remove(var1.aB());
        this.k.remove(var1.b_());
        this.a(new ic(var1.b_(), false, 9999));
    }

    public String a(SocketAddress var1, GameProfile var2) {
        if (this.g.a(var2.getName())) {
            lb var8 = (lb)this.g.c().get(var2.getName());
            String var9 = "You are banned from this server!\nReason: " + var8.f();
            if (var8.d() != null) {
                var9 = var9 + "\nYour ban will be removed on " + e.format(var8.d());
            }

            return var9;
        } else {
            if (!this.c(var2.getName())) {
                return "You are not white-listed on this server!";
            }

            String var3 = var1.toString();
            var3 = var3.substring(var3.indexOf("/") + 1);
            var3 = var3.substring(0, var3.indexOf(":"));
            if (this.h.a(var3)) {
                lb var4 = (lb)this.h.c().get(var3);
                String var5 = "Your IP address is banned from this server!\nReason: " + var4.f();
                if (var4.d() != null) {
                    var5 = var5 + "\nYour ban will be removed on " + e.format(var4.d());
                }

                return var5;
            } else {
                return this.a.size() >= this.c ? "The server is full!" : null;
            }
        }
    }

    public np a(GameProfile var1) {
        ArrayList var2 = Lists.newArrayList();

        for (int var3 = 0; var3 < this.a.size(); var3++) {
            np var4 = (np)this.a.get(var3);
            if (var4.b_().equalsIgnoreCase(var1.getName())) {
                var2.add(var4);
            }
        }

        for (np var7 : var2) {
            var7.a.c("You logged in from another location");
        }

        nq var6;
        if (this.f.Q()) {
            var6 = new ne(this.f.a(0));
        } else {
            var6 = new nq(this.f.a(0));
        }

        return new np(this.f, this.f.a(0), var1, var6);
    }

    public np a(np var1, int var2, boolean var3) {
        var1.u().s().a(var1);
        var1.u().s().b(var1);
        var1.u().t().c(var1);
        this.a.remove(var1);
        this.f.a(var1.ap).f(var1);
        cw var4 = var1.bO();
        boolean var5 = var1.bP();
        var1.ap = var2;
        nq var6;
        if (this.f.Q()) {
            var6 = new ne(this.f.a(var1.ap));
        } else {
            var6 = new nq(this.f.a(var1.ap));
        }

        np var7 = new np(this.f, this.f.a(var1.ap), var1.bK(), var6);
        var7.a = var1.a;
        var7.a(var1, var3);
        var7.d(var1.A());
        nm var8 = this.f.a(var1.ap);
        this.a(var7, var1, var8);
        if (var4 != null) {
            cw var9 = zh.a(this.f.a(var1.ap), var4, var5);
            if (var9 != null) {
                var7.b(var9.n() + 0.5F, var9.o() + 0.1F, var9.p() + 0.5F, 0.0F, 0.0F);
                var7.a(var4, var5);
            } else {
                var7.a.a(new hj(0, 0.0F));
            }
        }

        var8.b.c((int)var7.s >> 4, (int)var7.u >> 4);

        while (!var8.a(var7, var7.C).isEmpty()) {
            var7.b(var7.s, var7.t + 1.0, var7.u);
        }

        var7.a.a(new ih(var7.ap, var7.o.aa(), var7.o.O().u(), var7.c.b()));
        cw var10 = var8.L();
        var7.a.a(var7.s, var7.t, var7.u, var7.y, var7.z);
        var7.a.a(new iu(var10));
        var7.a.a(new ip(var7.bH, var7.bG, var7.bF));
        this.b(var7, var8);
        var8.t().a(var7);
        var8.d(var7);
        this.a.add(var7);
        var7.f();
        var7.f(var7.aU());
        return var7;
    }

    public void a(np var1, int var2) {
        int var3 = var1.ap;
        nm var4 = this.f.a(var1.ap);
        var1.ap = var2;
        nm var5 = this.f.a(var1.ap);
        var1.a.a(new ih(var1.ap, var1.o.aa(), var1.o.O().u(), var1.c.b()));
        var4.f(var1);
        var1.K = false;
        this.a(var1, var3, var4, var5);
        this.a(var1, var4);
        var1.a.a(var1.s, var1.t, var1.u, var1.y, var1.z);
        var1.c.a(var5);
        this.b(var1, var5);
        this.f(var1);

        for (rq var7 : var1.aS()) {
            var1.a.a(new jb(var1.A(), var7));
        }
    }

    public void a(ru var1, int var2, nm var3, nm var4) {
        double var5 = var1.s;
        double var7 = var1.u;
        double var9 = 8.0;
        float var11 = var1.y;
        var3.A.a("moving");
        if (var1.ap == -1) {
            var5 /= var9;
            var7 /= var9;
            var1.b(var5, var1.t, var7, var1.y, var1.z);
            if (var1.aa()) {
                var3.a(var1, false);
            }
        } else if (var1.ap == 0) {
            var5 *= var9;
            var7 *= var9;
            var1.b(var5, var1.t, var7, var1.y, var1.z);
            if (var1.aa()) {
                var3.a(var1, false);
            }
        } else {
            cw var12;
            if (var2 == 1) {
                var12 = var4.L();
            } else {
                var12 = var4.m();
            }

            var5 = var12.n();
            var1.t = var12.o();
            var7 = var12.p();
            var1.b(var5, var1.t, var7, 90.0F, 0.0F);
            if (var1.aa()) {
                var3.a(var1, false);
            }
        }

        var3.A.b();
        if (var2 != 1) {
            var3.A.a("placing");
            var5 = py.a((int)var5, -29999872, 29999872);
            var7 = py.a((int)var7, -29999872, 29999872);
            if (var1.aa()) {
                var1.b(var5, var1.t, var7, var1.y, var1.z);
                var4.u().a(var1, var11);
                var4.d(var1);
                var4.a(var1, false);
            }

            var3.A.b();
        }

        var1.a(var4);
    }

    public void b() {
        if (++this.q > 600) {
            this.q = 0;
        }

        if (this.q < this.a.size()) {
            np var1 = (np)this.a.get(this.q);
            this.a(new ic(var1.b_(), true, var1.h));
        }
    }

    public void a(gf var1) {
        for (int var2 = 0; var2 < this.a.size(); var2++) {
            ((np)this.a.get(var2)).a.a(var1);
        }
    }

    public void a(gf var1, int var2) {
        for (int var3 = 0; var3 < this.a.size(); var3++) {
            np var4 = (np)this.a.get(var3);
            if (var4.ap == var2) {
                var4.a.a(var1);
            }
        }
    }

    public String c() {
        String var1 = "";

        for (int var2 = 0; var2 < this.a.size(); var2++) {
            if (var2 > 0) {
                var1 = var1 + ", ";
            }

            var1 = var1 + ((np)this.a.get(var2)).b_();
        }

        return var1;
    }

    public String[] d() {
        String[] var1 = new String[this.a.size()];

        for (int var2 = 0; var2 < this.a.size(); var2++) {
            var1[var2] = ((np)this.a.get(var2)).b_();
        }

        return var1;
    }

    public lc e() {
        return this.g;
    }

    public lc f() {
        return this.h;
    }

    public void a(String var1) {
        this.i.add(var1.toLowerCase());
    }

    public void b(String var1) {
        this.i.remove(var1.toLowerCase());
    }

    public boolean c(String var1) {
        var1 = var1.trim().toLowerCase();
        return !this.m || this.i.contains(var1) || this.j.contains(var1);
    }

    public boolean d(String var1) {
        return this.i.contains(var1.trim().toLowerCase()) || this.f.M() && this.f.b[0].O().v() && this.f.L().equalsIgnoreCase(var1) || this.p;
    }

    public np e(String var1) {
        for (np var3 : this.a) {
            if (var3.b_().equalsIgnoreCase(var1)) {
                return var3;
            }
        }

        return null;
    }

    public void a(double var1, double var3, double var5, double var7, int var9, gf var10) {
        this.a(null, var1, var3, var5, var7, var9, var10);
    }

    public void a(zh var1, double var2, double var4, double var6, double var8, int var10, gf var11) {
        for (int var12 = 0; var12 < this.a.size(); var12++) {
            np var13 = (np)this.a.get(var12);
            if (var13 != var1 && var13.ap == var10) {
                double var14 = var2 - var13.s;
                double var16 = var4 - var13.t;
                double var18 = var6 - var13.u;
                if (var14 * var14 + var16 * var16 + var18 * var18 < var8 * var8) {
                    var13.a.a(var11);
                }
            }
        }
    }

    public void g() {
        for (int var1 = 0; var1 < this.a.size(); var1++) {
            this.b((np)this.a.get(var1));
        }
    }

    public void f(String var1) {
        this.j.add(var1);
    }

    public void g(String var1) {
        this.j.remove(var1);
    }

    public Set h() {
        return this.j;
    }

    public Set i() {
        return this.i;
    }

    public void j() {
    }

    public void b(np var1, nm var2) {
        var1.a.a(new iv(var2.J(), var2.K(), var2.P().b("doDaylightCycle")));
        if (var2.R()) {
            var1.a.a(new hj(1, 0.0F));
            var1.a.a(new hj(7, var2.j(1.0F)));
            var1.a.a(new hj(8, var2.h(1.0F)));
        }
    }

    public void f(np var1) {
        var1.a(var1.bn);
        var1.r();
        var1.a.a(new ij(var1.bm.c));
    }

    public int k() {
        return this.a.size();
    }

    public int l() {
        return this.c;
    }

    public String[] m() {
        return this.f.b[0].N().e().f();
    }

    @Environment(EnvType.SERVER)
    public boolean n() {
        return this.m;
    }

    public List h(String var1) {
        ArrayList var2 = Lists.newArrayList();

        for (np var4 : this.a) {
            if (var4.v().equals(var1)) {
                var2.add(var4);
            }
        }

        return var2;
    }

    public void a(boolean var1) {
        this.m = var1;
    }

    public MinecraftServer p() {
        return this.f;
    }

    public int o() {
        return this.n;
    }

    @Environment(EnvType.CLIENT)
    public void a(ahv var1) {
        this.o = var1;
    }

    private void a(np var1, np var2, ahn var3) {
        if (var2 != null) {
            var1.c.a(var2.c.b());
        } else if (this.o != null) {
            var1.c.a(this.o);
        }

        var1.c.b(var3.O().r());
    }

    public ea q() {
        return null;
    }

    @Environment(EnvType.CLIENT)
    public void b(boolean var1) {
        this.p = var1;
    }

    public void r() {
        for (int var1 = 0; var1 < this.a.size(); var1++) {
            ((np)this.a.get(var1)).a.c("Server closed");
        }
    }

    public void a(fv var1, boolean var2) {
        this.f.a(var1);
        int var3 = var2 ? 1 : 0;
        this.a(new gx(var1, (byte)var3));
    }

    public void a(fv var1) {
        this.a(var1, true);
    }

    public ox i(String var1) {
        ox var2 = (ox)this.k.get(var1);
        if (var2 == null) {
            var2 = new ox(this.f, new File(this.f.a(0).N().b(), "stats/" + var1 + ".json"));
            var2.a();
            this.k.put(var1, var2);
        }

        return var2;
    }

    public void a(int var1) {
        this.n = var1;
        if (this.f.b != null) {
            for (nm var5 : this.f.b) {
                if (var5 != null) {
                    var5.t().a(var1);
                }
            }
        }
    }

    public np a(UUID var1) {
        return (np)this.b.get(var1);
    }
}

