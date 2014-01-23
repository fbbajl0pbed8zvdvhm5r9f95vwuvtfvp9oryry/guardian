import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import io.netty.buffer.Unpooled;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;
import java.util.Set;
import net.minecraft.server.MinecraftServer;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class oa implements jc {
    private static final Logger c = LogManager.getLogger();
    public final fa a;
    private final MinecraftServer d;
    public np b;
    private int e;
    private int f;
    private int g;
    private boolean h;
    private int i;
    private long j;
    private static Random k = new Random();
    private long l;
    private int m;
    private int n;
    private pq o = new pq();
    private double p;
    private double q;
    private double r;
    private boolean s = true;

    public oa(MinecraftServer var1, fa var2, np var3) {
        this.d = var1;
        this.a = var2;
        var2.a(this);
        this.b = var3;
        var3.a = this;
    }

    @Override
    public void a() {
        this.h = false;
        this.e++;
        this.d.a.a("keepAlive");
        if (this.e - this.l > 40L) {
            this.l = this.e;
            this.j = this.d();
            this.i = (int)this.j;
            this.a(new hk(this.i));
        }

        if (this.m > 0) {
            this.m--;
        }

        if (this.n > 0) {
            this.n--;
        }

        this.d.a.c("playerTick");
        this.d.a.b();
    }

    public fa b() {
        return this.a;
    }

    public void c(String var1) {
        gc var2 = new gc(var1);
        this.a.a(new hg(var2), new ob(this, var2));
        this.a.g();
    }

    @Override
    public void a(jz var1) {
        this.b.a(var1.c(), var1.d(), var1.e(), var1.f());
    }

    @Override
    public void a(jq var1) {
        nm var2 = this.d.a(this.b.ap);
        this.h = true;
        if (!this.b.i) {
            if (!this.s) {
                double var3 = var1.c() - this.p;
                double var5 = var1.d() - this.q;
                double var7 = var1.e() - this.r;
                if (var3 * var3 + var5 * var5 + var7 * var7 < 0.25) {
                    this.s = true;
                }
            }

            if (this.s) {
                this.f = this.e;
                if (this.b.m != null) {
                    float var35 = this.b.y;
                    float var4 = this.b.z;
                    this.b.m.ad();
                    double var37 = this.b.s;
                    double var39 = this.b.t;
                    double var40 = this.b.u;
                    if (var1.k()) {
                        var35 = var1.g();
                        var4 = var1.h();
                    }

                    this.b.D = var1.i();
                    this.b.l();
                    this.b.V = 0.0F;
                    this.b.a(var37, var39, var40, var35, var4);
                    if (this.b.m != null) {
                        this.b.m.ad();
                    }

                    this.d.ag().d(this.b);
                    if (this.s) {
                        this.p = this.b.s;
                        this.q = this.b.t;
                        this.r = this.b.u;
                    }

                    var2.g(this.b);
                    return;
                }

                if (this.b.bp()) {
                    this.b.l();
                    this.b.a(this.p, this.q, this.r, this.b.y, this.b.z);
                    var2.g(this.b);
                    return;
                }

                double var34 = this.b.t;
                this.p = this.b.s;
                this.q = this.b.t;
                this.r = this.b.u;
                double var36 = this.b.s;
                double var38 = this.b.t;
                double var9 = this.b.u;
                float var11 = this.b.y;
                float var12 = this.b.z;
                if (var1.j() && var1.d() == -999.0 && var1.f() == -999.0) {
                    var1.a(false);
                }

                if (var1.j()) {
                    var36 = var1.c();
                    var38 = var1.d();
                    var9 = var1.e();
                    double var13 = var1.f() - var1.d();
                    if (!this.b.bp() && (var13 > 1.65 || var13 < 0.1)) {
                        this.c("Illegal stance");
                        c.warn(this.b.b_() + " had an illegal stance: " + var13);
                        return;
                    }

                    if (Math.abs(var1.c()) > 3.2E7 || Math.abs(var1.e()) > 3.2E7) {
                        this.c("Illegal position");
                        return;
                    }
                }

                if (var1.k()) {
                    var11 = var1.g();
                    var12 = var1.h();
                }

                this.b.l();
                this.b.V = 0.0F;
                this.b.a(this.p, this.q, this.r, var11, var12);
                if (!this.s) {
                    return;
                }

                double var41 = var36 - this.b.s;
                double var15 = var38 - this.b.t;
                double var17 = var9 - this.b.u;
                double var19 = Math.min(Math.abs(var41), Math.abs(this.b.v));
                double var21 = Math.min(Math.abs(var15), Math.abs(this.b.w));
                double var23 = Math.min(Math.abs(var17), Math.abs(this.b.x));
                double var25 = var19 * var19 + var21 * var21 + var23 * var23;
                if (var25 > 100.0 && (!this.d.M() || !this.d.L().equals(this.b.b_()))) {
                    c.warn(this.b.b_() + " moved too quickly! " + var41 + "," + var15 + "," + var17 + " (" + var19 + ", " + var21 + ", " + var23 + ")");
                    this.a(this.p, this.q, this.r, this.b.y, this.b.z);
                    return;
                }

                float var27 = 0.0625F;
                boolean var28 = var2.a(this.b, this.b.C.d(var27, var27, var27)).isEmpty();
                if (this.b.D && !var1.i() && var15 > 0.0) {
                    this.b.bm();
                }

                this.b.d(var41, var15, var17);
                this.b.D = var1.i();
                this.b.k(var41, var15, var17);
                double var29 = var15;
                var41 = var36 - this.b.s;
                var15 = var38 - this.b.t;
                if (var15 > -0.5 || var15 < 0.5) {
                    var15 = 0.0;
                }

                var17 = var9 - this.b.u;
                var25 = var41 * var41 + var15 * var15 + var17 * var17;
                boolean var31 = false;
                if (var25 > 0.0625 && !this.b.bp() && !this.b.c.d()) {
                    var31 = true;
                    c.warn(this.b.b_() + " moved wrongly!");
                }

                this.b.a(var36, var38, var9, var11, var12);
                boolean var32 = var2.a(this.b, this.b.C.d(var27, var27, var27)).isEmpty();
                if (var28 && (var31 || !var32) && !this.b.bp()) {
                    this.a(this.p, this.q, this.r, var11, var12);
                    return;
                }

                bbd var33 = this.b.C.b(var27, var27, var27).a(0.0, -0.55, 0.0);
                if (this.d.ab() || this.b.c.d() || var2.c(var33)) {
                    this.g = 0;
                } else if (var29 >= -0.03125) {
                    this.g++;
                    if (this.g > 80) {
                        c.warn(this.b.b_() + " was kicked for floating too long!");
                        this.c("Flying is not enabled on this server");
                        return;
                    }
                }

                this.b.D = var1.i();
                this.d.ag().d(this.b);
                this.b.a(this.b.t - var34, var1.i());
            } else if (this.e - this.f > 20) {
                this.a(this.p, this.q, this.r, this.b.y, this.b.z);
            }
        }
    }

    public void a(double var1, double var3, double var5, float var7, float var8) {
        this.a(var1, var3, var5, var7, var8, Collections.emptySet());
    }

    public void a(double var1, double var3, double var5, float var7, float var8, Set var9) {
        this.s = false;
        this.p = var1;
        this.q = var3;
        this.r = var5;
        if (var9.contains(gh.a)) {
            this.p = this.p + this.b.s;
        }

        if (var9.contains(gh.b)) {
            this.q = this.q + this.b.t;
        }

        if (var9.contains(gh.c)) {
            this.r = this.r + this.b.u;
        }

        float var10 = var7;
        float var11 = var8;
        if (var9.contains(gh.d)) {
            var10 += this.b.y;
        }

        if (var9.contains(gh.e)) {
            var11 += this.b.z;
        }

        this.b.a(this.p, this.q, this.r, var10, var11);
        this.b.a.a(new gg(var1, var3, var5, var7, var8, var9));
    }

    @Override
    public void a(jv var1) {
        nm var2 = this.d.a(this.b.ap);
        cw var3 = var1.c();
        this.b.y();
        switch (var1.e()) {
            case e:
                this.b.a(false);
                return;
            case d:
                this.b.a(true);
                return;
            case f:
                this.b.bB();
                return;
            case a:
            case b:
            case c:
                double var4 = this.b.s - (var3.n() + 0.5);
                double var6 = this.b.t - (var3.o() + 0.5) + 1.5;
                double var8 = this.b.u - (var3.p() + 0.5);
                double var10 = var4 * var4 + var6 * var6 + var8 * var8;
                if (var10 > 36.0) {
                    return;
                } else {
                    if (var3.o() >= this.d.ae()) {
                        return;
                    }

                    if (var1.e() == jw.a) {
                        if (!this.d.a(var2, var3, this.b)) {
                            this.b.c.a(var3, var1.d());
                        } else {
                            this.b.a.a(new gu(var2, var3));
                        }
                    } else {
                        if (var1.e() == jw.c) {
                            this.b.c.a(var3);
                        } else if (var1.e() == jw.b) {
                            this.b.c.e();
                        }

                        if (var2.c(var3).o() != ayc.a) {
                            this.b.a.a(new gu(var2, var3));
                        }
                    }

                    return;
                }
            default:
                throw new IllegalArgumentException("Invalid player action");
        }
    }

    @Override
    public void a(ke var1) {
        nm var2 = this.d.a(this.b.ap);
        ado var3 = this.b.bm.j();
        boolean var4 = false;
        cw var5 = var1.c();
        de var6 = de.a(var1.d());
        this.b.y();
        if (var1.d() == 255) {
            if (var3 == null) {
                return;
            }

            this.b.c.a(this.b, var2, var3);
        } else if (var5.o() < this.d.ae() - 1 || var6 != de.b && var5.o() < this.d.ae()) {
            if (this.s && this.b.e(var5.n() + 0.5, var5.o() + 0.5, var5.p() + 0.5) < 64.0 && !this.d.a(var2, var5, this.b)) {
                this.b.c.a(this.b, var2, var3, var5, var6, var1.f(), var1.g(), var1.h());
            }

            var4 = true;
        } else {
            gd var7 = new gd("build.tooHigh", this.d.ae());
            var7.b().a(a.m);
            this.b.a.a(new gx(var7));
            var4 = true;
        }

        if (var4) {
            this.b.a.a(new gu(var2, var5));
            this.b.a.a(new gu(var2, var5.a(var6)));
        }

        var3 = this.b.bm.j();
        if (var3 != null && var3.b == 0) {
            this.b.bm.a[this.b.bm.c] = null;
            var3 = null;
        }

        if (var3 == null || var3.n() == 0) {
            this.b.g = true;
            this.b.bm.a[this.b.bm.c] = ado.b(this.b.bm.a[this.b.bm.c]);
            abk var9 = this.b.bo.a(this.b.bm, this.b.bm.c);
            this.b.bo.b();
            this.b.g = false;
            if (!ado.b(this.b.bm.j(), var1.e())) {
                this.a(new he(this.b.bo.d, var9.e, this.b.bm.j()));
            }
        }
    }

    @Override
    public void a(fv var1) {
        c.info(this.b.b_() + " lost connection: " + var1);
        this.d.av();
        gd var2 = new gd("multiplayer.player.left", this.b.c_());
        var2.b().a(a.o);
        this.d.ag().a(var2);
        this.b.q();
        this.d.ag().e(this.b);
        if (this.d.M() && this.b.b_().equals(this.d.L())) {
            c.info("Stopping singleplayer server as player logged out");
            this.d.r();
        }
    }

    public void a(gf var1) {
        if (var1 instanceof gx) {
            gx var2 = (gx)var1;
            zk var3 = this.b.x();
            if (var3 == zk.c) {
                return;
            }

            if (var3 == zk.b && !var2.d()) {
                return;
            }
        }

        try {
            this.a.a(var1);
        } catch (Throwable var5) {
            b var6 = b.a(var5, "Sending packet");
            j var4 = var6.a("Packet being sent");
            var4.a("Packet class", new oc(this, var1));
            throw new q(var6);
        }
    }

    @Override
    public void a(ka var1) {
        if (var1.c() >= 0 && var1.c() < zf.k()) {
            this.b.bm.c = var1.c();
            this.b.y();
        } else {
            c.warn(this.b.b_() + " tried to set an invalid carried item");
        }
    }

    @Override
    public void a(je var1) {
        if (this.b.x() == zk.c) {
            gd var5 = new gd("chat.cannotSend");
            var5.b().a(a.m);
            this.a(new gx(var5));
        } else {
            this.b.y();
            String var2 = var1.c();
            var2 = StringUtils.normalizeSpace(var2);

            for (int var3 = 0; var3 < var2.length(); var3++) {
                if (!r.a(var2.charAt(var3))) {
                    this.c("Illegal characters in chat");
                    return;
                }
            }

            if (var2.startsWith("/")) {
                this.d(var2);
            } else {
                gd var6 = new gd("chat.type.text", this.b.c_(), var2);
                this.d.ag().a(var6, false);
            }

            this.m += 20;
            if (this.m > 200 && !this.d.ag().d(this.b.b_())) {
                this.c("disconnect.spam");
            }
        }
    }

    private void d(String var1) {
        this.d.I().a(this.b, var1);
    }

    @Override
    public void a(kd var1) {
        this.b.y();
        this.b.bd();
    }

    @Override
    public void a(jx var1) {
        this.b.y();
        switch (var1.d()) {
            case a:
                this.b.b(true);
                break;
            case b:
                this.b.b(false);
                break;
            case d:
                this.b.c(true);
                break;
            case e:
                this.b.c(false);
                break;
            case c:
                this.b.a(false, true, true);
                this.s = false;
                break;
            case f:
                if (this.b.m != null && this.b.m instanceof wh) {
                    ((wh)this.b.m).v(var1.e());
                }
                break;
            case g:
                if (this.b.m != null && this.b.m instanceof wh) {
                    ((wh)this.b.m).g(this.b);
                }
                break;
            default:
                throw new IllegalArgumentException("Invalid client command!");
        }
    }

    @Override
    public void a(jn var1) {
        nm var2 = this.d.a(this.b.ap);
        ru var3 = var1.a(var2);
        this.b.y();
        if (var3 != null) {
            boolean var4 = this.b.q(var3);
            double var5 = 36.0;
            if (!var4) {
                var5 = 9.0;
            }

            if (this.b.f(var3) < var5) {
                if (var1.c() == jo.a) {
                    this.b.r(var3);
                } else if (var1.c() == jo.b) {
                    if (var3 instanceof xj || var3 instanceof sm || var3 instanceof zm || var3 == this.b) {
                        this.c("Attempting to attack an invalid entity");
                        this.d.f("Player " + this.b.b_() + " tried to attack an invalid entity");
                        return;
                    }

                    this.b.s(var3);
                }
            }
        }
    }

    @Override
    public void a(jf var1) {
        this.b.y();
        jg var2 = var1.c();
        switch (var2) {
            case a:
                if (this.b.i) {
                    this.b = this.d.ag().a(this.b, 0, true);
                } else if (this.b.u().O().t()) {
                    if (this.d.M() && this.b.b_().equals(this.d.L())) {
                        this.b.a.c("You have died. Game over, man, it's game over!");
                        this.d.T();
                    } else {
                        lb var3 = new lb(this.b.b_());
                        var3.b("Death in Hardcore");
                        this.d.ag().e().a(var3);
                        this.b.a.c("You have died. Game over, man, it's game over!");
                    }
                } else {
                    if (this.b.aU() > 0.0F) {
                        return;
                    }

                    this.b = this.d.ag().a(this.b, 0, false);
                }
                break;
            case b:
                this.b.z().a(this.b);
                break;
            case c:
                this.b.a(ot.f);
        }
    }

    @Override
    public void a(jl var1) {
        this.b.p();
    }

    @Override
    public void a(jk var1) {
        this.b.y();
        if (this.b.bo.d == var1.c() && this.b.bo.c(this.b)) {
            ado var2 = this.b.bo.a(var1.d(), var1.e(), var1.h(), this.b);
            if (ado.b(var1.g(), var2)) {
                this.b.a.a(new gz(var1.c(), var1.f(), true));
                this.b.g = true;
                this.b.bo.b();
                this.b.o();
                this.b.g = false;
            } else {
                this.o.a(this.b.bo.d, var1.f());
                this.b.a.a(new gz(var1.c(), var1.f(), false));
                this.b.bo.a(this.b, false);
                ArrayList var3 = Lists.newArrayList();

                for (int var4 = 0; var4 < this.b.bo.c.size(); var4++) {
                    var3.add(((abk)this.b.bo.c.get(var4)).d());
                }

                this.b.a(this.b.bo, var3);
            }
        }
    }

    @Override
    public void a(jj var1) {
        this.b.y();
        if (this.b.bo.d == var1.c() && this.b.bo.c(this.b)) {
            this.b.bo.a(this.b, var1.d());
            this.b.bo.b();
        }
    }

    @Override
    public void a(kb var1) {
        if (this.b.c.d()) {
            boolean var2 = var1.c() < 0;
            ado var3 = var1.d();
            boolean var4 = var1.c() >= 1 && var1.c() < 36 + zf.k();
            boolean var5 = var3 == null || var3.b() != null;
            boolean var6 = var3 == null || var3.k() >= 0 && var3.b <= 64 && var3.b > 0;
            if (var4 && var5 && var6) {
                if (var3 == null) {
                    this.b.bn.a(var1.c(), null);
                } else {
                    this.b.bn.a(var1.c(), var3);
                }

                this.b.bn.a(this.b, true);
            } else if (var2 && var5 && var6 && this.n < 200) {
                this.n += 20;
                xj var7 = this.b.a(var3, true);
                if (var7 != null) {
                    var7.e();
                }
            }
        }
    }

    @Override
    public void a(ji var1) {
        Short var2 = (Short)this.o.a(this.b.bo.d);
        if (var2 != null && var1.d() == var2 && this.b.bo.d == var1.c() && !this.b.bo.c(this.b)) {
            this.b.bo.a(this.b, true);
        }
    }

    @Override
    public void a(kc var1) {
        this.b.y();
        nm var2 = this.d.a(this.b.ap);
        cw var3 = var1.c();
        if (var2.e(var3)) {
            app var4 = var2.r(var3);
            if (var4 instanceof aqm) {
                aqm var5 = (aqm)var4;
                if (!var5.a() || var5.b() != this.b) {
                    this.d.f("Player " + this.b.b_() + " just tried to change non-editable sign");
                    return;
                }
            }

            for (int var8 = 0; var8 < 4; var8++) {
                boolean var6 = true;
                if (var1.d()[var8].length() > 15) {
                    var6 = false;
                } else {
                    for (int var7 = 0; var7 < var1.d()[var8].length(); var7++) {
                        if (!r.a(var1.d()[var8].charAt(var7))) {
                            var6 = false;
                        }
                    }
                }

                if (!var6) {
                    var1.d()[var8] = "!?";
                }
            }

            if (var4 instanceof aqm) {
                aqm var9 = (aqm)var4;
                System.arraycopy(var1.d(), 0, var9.a, 0, 4);
                var9.f();
                var2.i(var3);
            }
        }
    }

    @Override
    public void a(jp var1) {
        if (var1.c() == this.i) {
            int var2 = (int)(this.d() - this.j);
            this.b.h = (this.b.h * 3 + var2) / 4;
        }
    }

    private long d() {
        return System.nanoTime() / 1000000L;
    }

    @Override
    public void a(ju var1) {
        this.b.bE.b = var1.d() && this.b.bE.c;
    }

    @Override
    public void a(jd var1) {
        ArrayList var2 = Lists.newArrayList();

        for (String var4 : this.d.a(this.b, var1.c())) {
            var2.add(var4);
        }

        this.b.a.a(new gw(var2.toArray(new String[var2.size()])));
    }

    @Override
    public void a(jh var1) {
        this.b.a(var1);
    }

    @Override
    public void a(jm var1) {
        if ("MC|BEdit".equals(var1.c())) {
            fk var2 = new fk(Unpooled.wrappedBuffer(var1.e()));

            try {
                ado var3 = var2.e();
                if (!aev.a(var3.q())) {
                    throw new IOException("Invalid book tag!");
                }

                ado var4 = this.b.bm.j();
                if (var3.b() == adp.bA && var3.b() == var4.b()) {
                    var4.a("pages", var3.q().c("pages", 8));
                }
            } catch (Exception var38) {
                c.error("Couldn't handle book info", var38);
            } finally {
                var2.release();
            }
        } else if ("MC|BSign".equals(var1.c())) {
            fk var40 = new fk(Unpooled.wrappedBuffer(var1.e()));

            try {
                ado var45 = var40.e();
                if (!aew.a(var45.q())) {
                    throw new IOException("Invalid book tag!");
                }

                ado var50 = this.b.bm.j();
                if (var45.b() == adp.bB && var50.b() == adp.bA) {
                    var50.a("author", new eo(this.b.b_()));
                    var50.a("title", new eo(var45.q().j("title")));
                    var50.a("pages", var45.q().c("pages", 8));
                    var50.a(adp.bB);
                }
            } catch (Exception var36) {
                c.error("Couldn't sign book", var36);
            } finally {
                var40.release();
            }
        } else if ("MC|TrSel".equals(var1.c())) {
            try {
                DataInputStream var41 = new DataInputStream(new ByteArrayInputStream(var1.e()));
                int var46 = var41.readInt();
                aac var51 = this.b.bo;
                if (var51 instanceof abf) {
                    ((abf)var51).e(var46);
                }
            } catch (Exception var35) {
                c.error("Couldn't select trade", var35);
            }
        } else if ("MC|AdvCdm".equals(var1.c())) {
            if (!this.d.ac()) {
                this.b.a(new gd("advMode.notEnabled"));
            } else if (this.b.a(2, "") && this.b.bE.d) {
                fk var42 = new fk(Unpooled.wrappedBuffer(var1.e()));

                try {
                    byte var47 = var42.readByte();
                    agz var52 = null;
                    if (var47 == 0) {
                        app var5 = this.b.o.r(new cw(var42.readInt(), var42.readInt(), var42.readInt()));
                        if (var5 instanceof apw) {
                            var52 = ((apw)var5).a();
                        }
                    } else if (var47 == 1) {
                        ru var54 = this.b.o.a(var42.readInt());
                        if (var54 instanceof xo) {
                            var52 = ((xo)var54).e();
                        }
                    }

                    String var55 = var42.c(var42.readableBytes());
                    if (var52 != null) {
                        var52.a(var55);
                        var52.f();
                        this.b.a(new gd("advMode.setCommand.success", var55));
                    }
                } catch (Exception var33) {
                    c.error("Couldn't set command block", var33);
                } finally {
                    var42.release();
                }
            } else {
                this.b.a(new gd("advMode.notAllowed"));
            }
        } else if ("MC|Beacon".equals(var1.c())) {
            if (this.b.bo instanceof aah) {
                try {
                    DataInputStream var43 = new DataInputStream(new ByteArrayInputStream(var1.e()));
                    int var48 = var43.readInt();
                    int var53 = var43.readInt();
                    aah var56 = (aah)this.b.bo;
                    abk var6 = var56.a(0);
                    if (var6.e()) {
                        var6.a(1);
                        qq var7 = var56.e();
                        var7.b(1, var48);
                        var7.b(2, var53);
                        var7.f();
                    }
                } catch (Exception var32) {
                    c.error("Couldn't set beacon", var32);
                }
            }
        } else if ("MC|ItemName".equals(var1.c()) && this.b.bo instanceof aae) {
            aae var44 = (aae)this.b.bo;
            if (var1.e() != null && var1.e().length >= 1) {
                String var49 = r.a(new String(var1.e(), Charsets.UTF_8));
                if (var49.length() <= 30) {
                    var44.a(var49);
                }
            } else {
                var44.a("");
            }
        }
    }

    @Override
    public void a(ff var1, ff var2) {
        if (var2 != ff.b) {
            throw new IllegalStateException("Unexpected change in protocol!");
        }
    }
}

