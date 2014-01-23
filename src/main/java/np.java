import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import org.apache.commons.io.Charsets;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class np extends zh implements aam {
    private static final Logger bL = LogManager.getLogger();
    private String bM = "en_US";
    public oa a;
    public final MinecraftServer b;
    public final nq c;
    public double d;
    public double e;
    public final List f = Lists.newLinkedList();
    private final List bN = Lists.newLinkedList();
    private final ox bO;
    private float bP = Float.MIN_VALUE;
    private float bQ = -1.0E8F;
    private int bR = -99999999;
    private boolean bS = true;
    private int bT = -99999999;
    private int bU = 60;
    private zk bV;
    private boolean bW = true;
    private long bX = 0L;
    private int bY;
    public boolean g;
    public int h;
    public boolean i;

    public np(MinecraftServer var1, nm var2, GameProfile var3, nq var4) {
        super(var2, var3);
        var4.b = this;
        this.c = var4;
        cw var5 = var2.L();
        if (!var2.s.p() && var2.O().r() != ahv.d) {
            int var6 = Math.max(5, var1.an() - 6);
            var5 = var2.q(var5.a(this.Z.nextInt(var6 * 2) - var6, 0, this.Z.nextInt(var6 * 2) - var6));
        }

        this.b = var1;
        this.bO = var1.ag().i(this.b_());
        this.W = 0.0F;
        this.L = 0.0F;
        this.a(var5, 0.0F, 0.0F);

        while (!var2.a(this, this.C).isEmpty()) {
            this.b(this.s, this.t + 1.0, this.u);
        }
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        if (var1.b("playerGameType", 99)) {
            if (MinecraftServer.H().ao()) {
                this.c.a(MinecraftServer.H().j());
            } else {
                this.c.a(ahv.a(var1.f("playerGameType")));
            }
        }
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("playerGameType", this.c.b().a());
    }

    @Override
    public void a(int var1) {
        super.a(var1);
        this.bT = -1;
    }

    @Override
    public void b(int var1) {
        super.b(var1);
        this.bT = -1;
    }

    public void f() {
        this.bo.a(this);
    }

    @Override
    protected void d_() {
        this.L = 0.0F;
    }

    @Override
    public float h() {
        return 1.62F;
    }

    @Override
    public void i() {
        super.i();
        this.a.a(new hz(this.aZ(), ib.a));
    }

    @Override
    public void j() {
        super.j();
        this.a.a(new hz(this.aZ(), ib.b));
    }

    @Override
    public void m_() {
        this.c.a();
        this.bU--;
        if (this.ad > 0) {
            this.ad--;
        }

        this.bo.b();
        if (!this.o.C && !this.bo.a(this)) {
            this.n();
            this.bo = this.bn;
        }

        while (!this.bN.isEmpty()) {
            int var1 = Math.min(this.bN.size(), Integer.MAX_VALUE);
            int[] var2 = new int[var1];
            Iterator var3 = this.bN.iterator();
            int var4 = 0;

            while (var3.hasNext() && var4 < var1) {
                var2[var4++] = (Integer)var3.next();
                var3.remove();
            }

            this.a.a(new ie(var2));
        }

        if (!this.f.isEmpty()) {
            ArrayList var6 = Lists.newArrayList();
            Iterator var7 = this.f.iterator();
            ArrayList var8 = Lists.newArrayList();

            while (var7.hasNext() && var6.size() < hn.c()) {
                ahg var9 = (ahg)var7.next();
                if (var9 != null) {
                    if (this.o.e(new cw(var9.a << 4, 0, var9.b << 4))) {
                        aqz var5 = this.o.b(var9.a, var9.b);
                        if (var5.i()) {
                            var6.add(var5);
                            var8.addAll(((nm)this.o).a(var9.a * 16, 0, var9.b * 16, var9.a * 16 + 16, 256, var9.b * 16 + 16));
                            var7.remove();
                        }
                    }
                } else {
                    var7.remove();
                }
            }

            if (!var6.isEmpty()) {
                this.a.a(new hn(var6));

                for (app var12 : var8) {
                    this.b(var12);
                }

                for (aqz var13 : var6) {
                    this.u().s().a(this, var13);
                }
            }
        }

        if (this.bX > 0L && this.b.ar() > 0 && MinecraftServer.aq() - this.bX > this.b.ar() * 1000 * 60) {
            this.a.c("You have been idle for too long!");
        }
    }

    public void l() {
        try {
            super.m_();

            for (int var1 = 0; var1 < this.bm.k_(); var1++) {
                ado var6 = this.bm.a(var1);
                if (var6 != null && var6.b().h()) {
                    gf var8 = ((acd)var6.b()).c(var6, this.o, this);
                    if (var8 != null) {
                        this.a.a(var8);
                    }
                }
            }

            if (this.aU() != this.bQ || this.bR != this.bp.a() || this.bp.e() == 0.0F != this.bS) {
                this.a.a(new iq(this.aU(), this.bp.a(), this.bp.e()));
                this.bQ = this.aU();
                this.bR = this.bp.a();
                this.bS = this.bp.e() == 0.0F;
            }

            if (this.aU() + this.bv() != this.bP) {
                this.bP = this.aU() + this.bv();

                for (bbh var9 : this.bW().a(bbr.f)) {
                    this.bW().a(this.b_(), var9).a(Arrays.asList(this));
                }
            }

            if (this.bG != this.bT) {
                this.bT = this.bG;
                this.a.a(new ip(this.bH, this.bG, this.bF));
            }

            if (this.aa % 20 * 5 == 0 && !this.z().a(ot.L)) {
                this.m();
            }
        } catch (Throwable var4) {
            b var2 = b.a(var4, "Ticking player");
            j var3 = var2.a("Player being ticked");
            this.a(var3);
            throw new q(var2);
        }
    }

    protected void m() {
        aif var1 = this.o.a(new cw(py.c(this.s), 0, py.c(this.u)));
        if (var1 != null) {
            String var2 = var1.ag;
            pi var3 = (pi)this.z().b(ot.L);
            if (var3 == null) {
                var3 = (pi)this.z().a(ot.L, new pi());
            }

            var3.add(var2);
            if (this.z().b(ot.L) && var3.size() == aif.n.size()) {
                HashSet var4 = Sets.newHashSet(aif.n);

                for (String var6 : var3) {
                    Iterator var7 = var4.iterator();

                    while (var7.hasNext()) {
                        aif var8 = (aif)var7.next();
                        if (var8.ag.equals(var6)) {
                            var7.remove();
                        }
                    }

                    if (var4.isEmpty()) {
                        break;
                    }
                }

                if (var4.isEmpty()) {
                    this.a(ot.L);
                }
            }
        }
    }

    @Override
    public void a(ri var1) {
        this.b.ag().a(this.aZ().b());
        if (!this.o.P().b("keepInventory")) {
            this.bm.o();
        }

        for (bbh var4 : this.o.Y().a(bbr.c)) {
            bbj var5 = this.bW().a(this.b_(), var4);
            var5.a();
        }

        sr var6 = this.ba();
        if (var6 != null) {
            int var7 = sc.a(var6);
            sd var8 = (sd)sc.a.get(var7);
            if (var8 != null) {
                this.a(var8.e, 1);
            }

            var6.b(this, this.ba);
        }

        this.a(pg.v, 1);
        this.aZ().g();
    }

    @Override
    public boolean a(ri var1, float var2) {
        if (this.b(var1)) {
            return false;
        }

        boolean var3 = this.b.W() && this.b.aa() && "fall".equals(var1.o);
        if (!var3 && this.bU > 0 && var1 != ri.i) {
            return false;
        }

        if (var1 instanceof rj) {
            ru var4 = var1.j();
            if (var4 instanceof zh && !this.a((zh)var4)) {
                return false;
            }

            if (var4 instanceof zm) {
                zm var5 = (zm)var4;
                if (var5.c instanceof zh && !this.a((zh)var5.c)) {
                    return false;
                }
            }
        }

        return super.a(var1, var2);
    }

    @Override
    public boolean a(zh var1) {
        return !this.b.aa() ? false : super.a(var1);
    }

    @Override
    public void c(int var1) {
        if (this.ap == 1 && var1 == 1) {
            this.a(ot.D);
            this.o.e(this);
            this.i = true;
            this.a.a(new hj(4, 0.0F));
        } else {
            if (this.ap == 0 && var1 == 1) {
                this.a(ot.C);
                cw var2 = this.b.a(var1).m();
                if (var2 != null) {
                    this.a.a(var2.n(), var2.o(), var2.p(), 0.0F, 0.0F);
                }

                var1 = 1;
            } else {
                this.a(ot.y);
            }

            this.b.ag().a(this, var1);
            this.bT = -1;
            this.bQ = -1.0F;
            this.bR = -1;
        }
    }

    private void b(app var1) {
        if (var1 != null) {
            gf var2 = var1.s();
            if (var2 != null) {
                this.a.a(var2);
            }
        }
    }

    @Override
    public void a(ru var1, int var2) {
        super.a(var1, var2);
        this.bo.b();
    }

    @Override
    public zj a(cw var1) {
        zj var2 = super.a(var1);
        if (var2 == zj.a) {
            id var3 = new id(this, var1);
            this.u().s().a(this, var3);
            this.a.a(this.s, this.t, this.u, this.y, this.z);
            this.a.a(var3);
        }

        return var2;
    }

    @Override
    public void a(boolean var1, boolean var2, boolean var3) {
        if (this.bp()) {
            this.u().s().b(this, new gp(this, 2));
        }

        super.a(var1, var2, var3);
        if (this.a != null) {
            this.a.a(this.s, this.t, this.u, this.y, this.z);
        }
    }

    @Override
    public void a(ru var1) {
        ru var2 = this.m;
        super.a(var1);
        if (var1 != var2) {
            this.a.a(new im(0, this, this.m));
            this.a.a(this.s, this.t, this.u, this.y, this.z);
        }
    }

    @Override
    protected void a(double var1, boolean var3, aju var4, cw var5) {
    }

    public void a(double var1, boolean var3) {
        int var4 = py.c(this.s);
        int var5 = py.c(this.t - 0.2F - this.L);
        int var6 = py.c(this.u);
        cw var7 = new cw(var4, var5, var6);
        aju var8 = this.o.c(var7);
        if (var8.o() == ayc.a) {
            int var9 = this.o.c(var7.b()).b();
            if (var9 == 11 || var9 == 32 || var9 == 21) {
                var7 = var7.b();
                var8 = this.o.c(var7);
            }
        }

        super.a(var1, var3, var8, var7);
    }

    @Override
    public void a(app var1) {
        if (var1 instanceof aqm) {
            ((aqm)var1).a(this);
            cw var2 = var1.w();
            this.a.a(new hx(var2));
        }
    }

    private void bX() {
        this.bY = this.bY % 100 + 1;
    }

    @Override
    public void a(qw var1) {
        this.bX();
        this.a.a(new hb(this.bY, var1.m(), var1.c_()));
        this.bo = var1.a(this.bm);
        this.bo.d = this.bY;
        this.bo.a(this);
    }

    @Override
    public void a(qq var1) {
        if (this.bo != this.bn) {
            this.n();
        }

        this.bX();
        this.a.a(new hb(this.bY, "minecraft:container", var1.c_(), var1.k_()));
        this.bo = new aan(this.bm, var1);
        this.bo.d = this.bY;
        this.bo.a(this);
    }

    @Override
    public void a(qz var1) {
        if (this.bo != this.bn) {
            this.n();
        }

        if (var1.j() && !this.a(var1.k())) {
            this.a.a(new gx(new gd("container.isLocked", var1.c_()), (byte)2));
            this.a.a(new hq("random.door_close", this.s, this.t, this.u, 1.0F, 1.0F));
        } else {
            this.bX();
            this.a.a(new hb(this.bY, var1.m(), var1.c_(), var1.k_()));
            this.bo = var1.a(this.bm);
            this.bo.d = this.bY;
            this.bo.a(this);
        }
    }

    @Override
    public void a(agw var1) {
        this.bX();
        this.bo = new abf(this.bm, var1, this.o);
        this.bo.d = this.bY;
        this.bo.a(this);
        abe var2 = ((abf)this.bo).e();
        fv var3 = var1.c_();
        this.a.a(new hb(this.bY, "minecraft:villager", var3, var2.k_()));
        agy var4 = var1.b(this);
        if (var4 != null) {
            fk var5 = new fk(Unpooled.buffer());

            try {
                var5.writeInt(this.bY);
                var4.a(var5);
                this.a.a(new hf("MC|TrList", var5));
            } catch (IOException var10) {
                bL.error("Couldn't send trade list", var10);
            } finally {
                var5.release();
            }
        }
    }

    @Override
    public void a(wh var1, qq var2) {
        if (this.bo != this.bn) {
            this.n();
        }

        this.bX();
        this.a.a(new hb(this.bY, "EntityHorse", var2.c_(), var2.k_(), var1.A()));
        this.bo = new aay(this.bm, var2, var1);
        this.bo.d = this.bY;
        this.bo.a(this);
    }

    @Override
    public void a(aac var1, int var2, ado var3) {
        if (!(var1.a(var2) instanceof abj)) {
            if (!this.g) {
                this.a.a(new he(var1.d, var2, var3));
            }
        }
    }

    public void a(aac var1) {
        this.a(var1, var1.a());
    }

    @Override
    public void a(aac var1, List var2) {
        this.a.a(new hc(var1.d, var2));
        this.a.a(new he(-1, -1, this.bm.q()));
    }

    @Override
    public void a(aac var1, int var2, int var3) {
        this.a.a(new hd(var1.d, var2, var3));
    }

    @Override
    public void a(aac var1, qq var2) {
        for (int var3 = 0; var3 < var2.i(); var3++) {
            this.a.a(new hd(var1.d, var3, var2.a_(var3)));
        }
    }

    @Override
    public void n() {
        this.a.a(new ha(this.bo.d));
        this.p();
    }

    public void o() {
        if (!this.g) {
            this.a.a(new he(-1, -1, this.bm.q()));
        }
    }

    public void p() {
        this.bo.b(this);
        this.bo = this.bn;
    }

    public void a(float var1, float var2, boolean var3, boolean var4) {
        if (this.m != null) {
            if (var1 >= -1.0F && var1 <= 1.0F) {
                this.bd = var1;
            }

            if (var2 >= -1.0F && var2 <= 1.0F) {
                this.be = var2;
            }

            this.bc = var3;
            this.b(var4);
        }
    }

    @Override
    public void a(oy var1, int var2) {
        if (var1 != null) {
            this.bO.b(this, var1, var2);

            for (bbh var4 : this.bW().a(var1.k())) {
                this.bW().a(this.b_(), var4).a();
            }

            if (this.bO.e()) {
                this.bO.a(this);
            }
        }
    }

    public void q() {
        if (this.l != null) {
            this.l.a(this);
        }

        if (this.bA) {
            this.a(true, false, false);
        }
    }

    public void r() {
        this.bQ = -1.0E8F;
    }

    @Override
    public void b(fv var1) {
        this.a.a(new gx(var1));
    }

    @Override
    protected void s() {
        this.a.a(new hh(this, (byte)9));
        super.s();
    }

    @Override
    public void a(ado var1, int var2) {
        super.a(var1, var2);
        if (var1 != null && var1.b() != null && var1.b().d(var1) == aes.b) {
            this.u().s().b(this, new gp(this, 3));
        }
    }

    @Override
    public void a(zh var1, boolean var2) {
        super.a(var1, var2);
        this.bT = -1;
        this.bQ = -1.0F;
        this.bR = -1;
        this.bN.addAll(((np)var1).bN);
    }

    @Override
    protected void a(rq var1) {
        super.a(var1);
        this.a.a(new jb(this.A(), var1));
    }

    @Override
    protected void a(rq var1, boolean var2) {
        super.a(var1, var2);
        this.a.a(new jb(this.A(), var1));
    }

    @Override
    protected void b(rq var1) {
        super.b(var1);
        this.a.a(new ig(this.A(), var1));
    }

    @Override
    public void a(double var1, double var3, double var5) {
        this.a.a(var1, var3, var5, this.y, this.z);
    }

    @Override
    public void b(ru var1) {
        this.u().s().b(this, new gp(var1, 4));
    }

    @Override
    public void c(ru var1) {
        this.u().s().b(this, new gp(var1, 5));
    }

    @Override
    public void t() {
        if (this.a != null) {
            this.a.a(new hy(this.bE));
        }
    }

    public nm u() {
        return (nm)this.o;
    }

    @Override
    public void a(ahv var1) {
        this.c.a(var1);
        this.a.a(new hj(3, var1.a()));
    }

    @Override
    public void a(fv var1) {
        this.a.a(new gx(var1));
    }

    @Override
    public boolean a(int var1, String var2) {
        if ("seed".equals(var2) && !this.b.W()) {
            return true;
        } else if (!"tell".equals(var2) && !"help".equals(var2) && !"me".equals(var2)) {
            return this.b.ag().d(this.b_()) ? this.b.m() >= var1 : false;
        } else {
            return true;
        }
    }

    public String v() {
        String var1 = this.a.a.b().toString();
        var1 = var1.substring(var1.indexOf("/") + 1);
        return var1.substring(0, var1.indexOf(":"));
    }

    public void a(jh var1) {
        this.bM = var1.c();
        this.bV = var1.e();
        this.bW = var1.f();
        this.C().b(10, (byte)var1.g());
    }

    public zk x() {
        return this.bV;
    }

    public void a(String var1) {
        this.a.a(new hf("MC|RPack", var1.getBytes(Charsets.UTF_8)));
    }

    @Override
    public cw e_() {
        return new cw(this.s, this.t + 0.5, this.u);
    }

    public void y() {
        this.bX = MinecraftServer.aq();
    }

    public ox z() {
        return this.bO;
    }

    @Override
    public void d(ru var1) {
        if (var1 instanceof zh) {
            this.a.a(new ie(var1.A()));
        } else {
            this.bN.add(var1.A());
        }
    }
}

