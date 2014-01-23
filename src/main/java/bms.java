import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.ClientBrandRetriever;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class bms implements gi {
    private static final Logger c = LogManager.getLogger();
    private final fa d;
    private bby e;
    private bmw f;
    private boolean g;
    private Map h = Maps.newHashMap();
    public List a = Lists.newArrayList();
    public int b = 20;
    private bfc i;
    private boolean j = false;
    private Random k = new Random();

    public bms(bby var1, bfc var2, fa var3) {
        this.e = var1;
        this.i = var2;
        this.d = var3;
    }

    public void c() {
        this.f = null;
    }

    @Override
    public void a() {
    }

    @Override
    public void a(hr var1) {
        this.e.c = new bmv(this.e, this);
        this.f = new bmw(this, new ahu(0L, var1.e(), false, var1.d(), var1.i()), var1.f(), var1.g(), this.e.z);
        this.e.u.au = var1.g();
        this.e.a(this.f);
        this.e.h.ap = var1.f();
        this.e.a(new bfa(this));
        this.e.h.d(var1.c());
        this.b = var1.h();
        this.e.c.a(var1.e());
        this.e.u.c();
        this.d.a(new jm("MC|Brand", ClientBrandRetriever.getClientModName().getBytes(Charsets.UTF_8)));
    }

    @Override
    public void a(gj var1) {
        double var2 = var1.d() / 32.0;
        double var4 = var1.e() / 32.0;
        double var6 = var1.f() / 32.0;
        ru var8 = null;
        if (var1.l() == 10) {
            var8 = xk.a(this.f, var2, var4, var6, xm.a(var1.m()));
        } else if (var1.l() == 90) {
            ru var9 = this.f.a(var1.m());
            if (var9 instanceof zh) {
                var8 = new xd(this.f, var2, var4, var6, (zh)var9);
            }

            var1.g(0);
        } else if (var1.l() == 60) {
            var8 = new zm(this.f, var2, var4, var6);
        } else if (var1.l() == 61) {
            var8 = new zt(this.f, var2, var4, var6);
        } else if (var1.l() == 71) {
            var8 = new sp(this.f, (int)var2, (int)var4, (int)var6, var1.m());
            var1.g(0);
        } else if (var1.l() == 77) {
            var8 = new sq(this.f, (int)var2, (int)var4, (int)var6);
            var1.g(0);
        } else if (var1.l() == 65) {
            var8 = new zw(this.f, var2, var4, var6);
        } else if (var1.l() == 72) {
            var8 = new zn(this.f, var2, var4, var6);
        } else if (var1.l() == 76) {
            var8 = new zp(this.f, var2, var4, var6, null);
        } else if (var1.l() == 63) {
            var8 = new zq(this.f, var2, var4, var6, var1.g() / 8000.0, var1.h() / 8000.0, var1.i() / 8000.0);
            var1.g(0);
        } else if (var1.l() == 64) {
            var8 = new zs(this.f, var2, var4, var6, var1.g() / 8000.0, var1.h() / 8000.0, var1.i() / 8000.0);
            var1.g(0);
        } else if (var1.l() == 66) {
            var8 = new zz(this.f, var2, var4, var6, var1.g() / 8000.0, var1.h() / 8000.0, var1.i() / 8000.0);
            var1.g(0);
        } else if (var1.l() == 62) {
            var8 = new zv(this.f, var2, var4, var6);
        } else if (var1.l() == 73) {
            var8 = new zy(this.f, var2, var4, var6, var1.m());
            var1.g(0);
        } else if (var1.l() == 75) {
            var8 = new zx(this.f, var2, var4, var6);
            var1.g(0);
        } else if (var1.l() == 1) {
            var8 = new xh(this.f, var2, var4, var6);
        } else if (var1.l() == 50) {
            var8 = new xx(this.f, var2, var4, var6, null);
        } else if (var1.l() == 51) {
            var8 = new wy(this.f, var2, var4, var6);
        } else if (var1.l() == 2) {
            var8 = new xj(this.f, var2, var4, var6);
        } else if (var1.l() == 70) {
            var8 = new xi(this.f, var2, var4, var6, aju.e(var1.m() & 65535), var1.m() >> 16);
            var1.g(0);
        }

        if (var8 != null) {
            var8.bZ = var1.d();
            var8.ca = var1.e();
            var8.cb = var1.f();
            var8.z = var1.j() * 360 / 256.0F;
            var8.y = var1.k() * 360 / 256.0F;
            ru[] var12 = var8.au();
            if (var12 != null) {
                int var10 = var1.c() - var8.A();

                for (int var11 = 0; var11 < var12.length; var11++) {
                    var12[var11].d(var12[var11].A() + var10);
                }
            }

            var8.d(var1.c());
            this.f.a(var1.c(), var8);
            if (var1.m() > 0) {
                if (var1.l() == 60) {
                    ru var13 = this.f.a(var1.m());
                    if (var13 instanceof sr) {
                        zm var14 = (zm)var8;
                        var14.c = var13;
                    }
                }

                var8.i(var1.g() / 8000.0, var1.h() / 8000.0, var1.i() / 8000.0);
            }
        }
    }

    @Override
    public void a(gk var1) {
        sm var2 = new sm(this.f, var1.d(), var1.e(), var1.f(), var1.g());
        var2.bZ = var1.d();
        var2.ca = var1.e();
        var2.cb = var1.f();
        var2.y = 0.0F;
        var2.z = 0.0F;
        var2.d(var1.c());
        this.f.a(var1.c(), var2);
    }

    @Override
    public void a(gl var1) {
        double var2 = var1.d() / 32.0;
        double var4 = var1.e() / 32.0;
        double var6 = var1.f() / 32.0;
        xg var8 = null;
        if (var1.g() == 1) {
            var8 = new xg(this.f, var2, var4, var6);
        }

        if (var8 != null) {
            var8.bZ = var1.d();
            var8.ca = var1.e();
            var8.cb = var1.f();
            var8.y = 0.0F;
            var8.z = 0.0F;
            var8.d(var1.c());
            this.f.c(var8);
        }
    }

    @Override
    public void a(gn var1) {
        sx var2 = new sx(this.f, var1.d(), var1.e(), var1.f(), var1.g(), var1.h());
        this.f.a(var1.c(), var2);
    }

    @Override
    public void a(in var1) {
        ru var2 = this.f.a(var1.c());
        if (var2 != null) {
            var2.i(var1.d() / 8000.0, var1.e() / 8000.0, var1.f() / 8000.0);
        }
    }

    @Override
    public void a(il var1) {
        ru var2 = this.f.a(var1.d());
        if (var2 != null && var1.c() != null) {
            var2.C().a(var1.c());
        }
    }

    @Override
    public void a(go var1) {
        double var2 = var1.f() / 32.0;
        double var4 = var1.g() / 32.0;
        double var6 = var1.h() / 32.0;
        float var8 = var1.i() * 360 / 256.0F;
        float var9 = var1.j() * 360 / 256.0F;
        boz var10 = new boz(this.e.f, var1.e());
        var10.p = var10.S = var10.bZ = var1.f();
        var10.q = var10.T = var10.ca = var1.g();
        var10.r = var10.U = var10.cb = var1.h();
        int var11 = var1.k();
        if (var11 == 0) {
            var10.bm.a[var10.bm.c] = null;
        } else {
            var10.bm.a[var10.bm.c] = new ado(adm.d(var11), 1, 0);
        }

        var10.a(var2, var4, var6, var8, var9);
        this.f.a(var1.d(), var10);
        List var12 = var1.c();
        if (var12 != null) {
            var10.C().a(var12);
        }
    }

    @Override
    public void a(iy var1) {
        ru var2 = this.f.a(var1.c());
        if (var2 != null) {
            var2.bZ = var1.d();
            var2.ca = var1.e();
            var2.cb = var1.f();
            double var3 = var2.bZ / 32.0;
            double var5 = var2.ca / 32.0 + 0.015625;
            double var7 = var2.cb / 32.0;
            float var9 = var1.g() * 360 / 256.0F;
            float var10 = var1.h() * 360 / 256.0F;
            var2.a(var3, var5, var7, var9, var10, 3);
        }
    }

    @Override
    public void a(ij var1) {
        if (var1.c() >= 0 && var1.c() < zf.k()) {
            this.e.h.bm.c = var1.c();
        }
    }

    @Override
    public void a(ht var1) {
        ru var2 = var1.a(this.f);
        if (var2 != null) {
            var2.bZ = var2.bZ + var1.c();
            var2.ca = var2.ca + var1.d();
            var2.cb = var2.cb + var1.e();
            double var3 = var2.bZ / 32.0;
            double var5 = var2.ca / 32.0;
            double var7 = var2.cb / 32.0;
            float var9 = var1.h() ? var1.f() * 360 / 256.0F : var2.y;
            float var10 = var1.h() ? var1.g() * 360 / 256.0F : var2.z;
            var2.a(var3, var5, var7, var9, var10, 3);
        }
    }

    @Override
    public void a(ii var1) {
        ru var2 = var1.a(this.f);
        if (var2 != null) {
            float var3 = var1.c() * 360 / 256.0F;
            var2.d(var3);
        }
    }

    @Override
    public void a(ie var1) {
        for (int var2 = 0; var2 < var1.c().length; var2++) {
            this.f.d(var1.c()[var2]);
        }
    }

    @Override
    public void a(gg var1) {
        boy var2 = this.e.h;
        double var3 = var1.c();
        double var5 = var1.d();
        double var7 = var1.e();
        float var9 = var1.f();
        float var10 = var1.g();
        if (var1.h().contains(gh.a)) {
            var3 += var2.s;
        } else {
            var2.v = 0.0;
        }

        if (var1.h().contains(gh.b)) {
            var5 += var2.t;
        } else {
            var5 += 1.62F;
            var2.w = 0.0;
        }

        if (var1.h().contains(gh.c)) {
            var7 += var2.u;
        } else {
            var2.x = 0.0;
        }

        if (var1.h().contains(gh.e)) {
            var10 += var2.z;
        }

        if (var1.h().contains(gh.d)) {
            var9 += var2.y;
        }

        var2.a(var3, var5, var7, var9, var10);
        this.d.a(new js(var2.s, var2.C.b, var2.t, var2.u, var1.f(), var1.g(), false));
        if (!this.g) {
            this.e.h.p = this.e.h.s;
            this.e.h.q = this.e.h.t;
            this.e.h.r = this.e.h.u;
            this.g = true;
            this.e.a((bfc)null);
        }
    }

    @Override
    public void a(gy var1) {
        int var2 = var1.c().a * 16;
        int var3 = var1.c().b * 16;
        if (var1.d() != null) {
            DataInputStream var4 = new DataInputStream(new ByteArrayInputStream(var1.d()));

            try {
                for (int var5 = 0; var5 < var1.e(); var5++) {
                    short var6 = var4.readShort();
                    short var7 = var4.readShort();
                    int var8 = var7 >> 4 & 4095;
                    int var9 = var7 & 15;
                    int var10 = var6 >> 12 & 15;
                    int var11 = var6 >> 8 & 15;
                    int var12 = var6 & 255;
                    this.f.b(new cw(var10 + var2, var12, var11 + var3), aju.e(var8), var9);
                }
            } catch (IOException var13) {
            }
        }
    }

    @Override
    public void a(hl var1) {
        if (var1.i()) {
            if (var1.g() == 0) {
                this.f.a(var1.e(), var1.f(), false);
                return;
            }

            this.f.a(var1.e(), var1.f(), true);
        }

        this.f.a(var1.e() << 4, 0, var1.f() << 4, (var1.e() << 4) + 15, 256, (var1.f() << 4) + 15);
        aqz var2 = this.f.b(var1.e(), var1.f());
        var2.a(var1.d(), var1.g(), var1.h(), var1.i());
        this.f.b(var1.e() << 4, 0, var1.f() << 4, (var1.e() << 4) + 15, 256, (var1.f() << 4) + 15);
        if (!var1.i() || !(this.f.s instanceof art)) {
            var2.l();
        }
    }

    @Override
    public void a(gu var1) {
        this.f.b(var1.d(), var1.c(), var1.e());
    }

    @Override
    public void a(hg var1) {
        this.d.a(var1.c());
    }

    @Override
    public void a(fv var1) {
        this.e.a((bmw)null);
        if (this.i != null) {
            this.e.a(new bhu(this.i, "disconnect.lost", var1));
        } else {
            this.e.a(new bel(new bjn(new bfn()), "disconnect.lost", var1));
        }
    }

    public void a(gf var1) {
        this.d.a(var1);
    }

    @Override
    public void a(ix var1) {
        ru var2 = this.f.a(var1.c());
        sr var3 = (sr)this.f.a(var1.d());
        if (var3 == null) {
            var3 = this.e.h;
        }

        if (var2 != null) {
            if (var2 instanceof sm) {
                this.f.a((ru)var2, "random.orb", 0.2F, ((this.k.nextFloat() - this.k.nextFloat()) * 0.7F + 1.0F) * 2.0F);
            } else {
                this.f.a((ru)var2, "random.pop", 0.2F, ((this.k.nextFloat() - this.k.nextFloat()) * 0.7F + 1.0F) * 2.0F);
            }

            this.e.k.a(new boq(this.e.f, var2, var3, -0.5F));
            this.f.d(var1.c());
        }
    }

    @Override
    public void a(gx var1) {
        if (var1.e() == 2) {
            this.e.r.a(var1.c(), false);
        } else {
            this.e.r.b().a(var1.c());
        }
    }

    @Override
    public void a(gp var1) {
        ru var2 = this.f.a(var1.c());
        if (var2 != null) {
            if (var1.d() == 0) {
                sr var3 = (sr)var2;
                var3.bd();
            } else if (var1.d() == 1) {
                var2.ak();
            } else if (var1.d() == 2) {
                zh var4 = (zh)var2;
                var4.a(false, false, false);
            } else if (var1.d() == 4) {
                this.e.k.a(new bnl(this.e.f, var2));
            } else if (var1.d() == 5) {
                bnl var5 = new bnl(this.e.f, var2, "magicCrit");
                this.e.k.a(var5);
            }
        }
    }

    @Override
    public void a(id var1) {
        var1.a(this.f).a(var1.c());
    }

    @Override
    public void a(gm var1) {
        double var2 = var1.f() / 32.0;
        double var4 = var1.g() / 32.0;
        double var6 = var1.h() / 32.0;
        float var8 = var1.l() * 360 / 256.0F;
        float var9 = var1.m() * 360 / 256.0F;
        sr var10 = (sr)sc.a(var1.e(), this.e.f);
        var10.bZ = var1.f();
        var10.ca = var1.g();
        var10.cb = var1.h();
        var10.aO = var1.n() * 360 / 256.0F;
        ru[] var11 = var10.au();
        if (var11 != null) {
            int var12 = var1.d() - var10.A();

            for (int var13 = 0; var13 < var11.length; var13++) {
                var11[var13].d(var11[var13].A() + var12);
            }
        }

        var10.d(var1.d());
        var10.a(var2, var4, var6, var8, var9);
        var10.v = var1.i() / 8000.0F;
        var10.w = var1.j() / 8000.0F;
        var10.x = var1.k() / 8000.0F;
        this.f.a(var1.d(), var10);
        List var14 = var1.c();
        if (var14 != null) {
            var10.C().a(var14);
        }
    }

    @Override
    public void a(iv var1) {
        this.e.f.a(var1.c());
        this.e.f.b(var1.d());
    }

    @Override
    public void a(iu var1) {
        this.e.h.a(var1.c(), true);
        this.e.f.O().a(var1.c());
    }

    @Override
    public void a(im var1) {
        ru var2 = this.f.a(var1.d());
        ru var3 = this.f.a(var1.e());
        if (var1.c() == 0) {
            boolean var4 = false;
            if (var1.d() == this.e.h.A()) {
                var2 = this.e.h;
                if (var3 instanceof xh) {
                    ((xh)var3).a(false);
                }

                var4 = var2.m == null && var3 != null;
            } else if (var3 instanceof xh) {
                ((xh)var3).a(true);
            }

            if (var2 == null) {
                return;
            }

            var2.a(var3);
            if (var4) {
                bcr var5 = this.e.u;
                this.e.r.a(bxe.a("mount.onboard", bcr.c(var5.Z.i())), false);
            }
        } else if (var1.c() == 1 && var2 != null && var2 instanceof ss) {
            if (var3 != null) {
                ((ss)var2).a(var3, false);
            } else {
                ((ss)var2).a(false, false);
            }
        }
    }

    @Override
    public void a(hh var1) {
        ru var2 = var1.a(this.f);
        if (var2 != null) {
            var2.a(var1.c());
        }
    }

    @Override
    public void a(iq var1) {
        this.e.h.m(var1.c());
        this.e.h.bS().a(var1.d());
        this.e.h.bS().b(var1.e());
    }

    @Override
    public void a(ip var1) {
        this.e.h.a(var1.c(), var1.d(), var1.e());
    }

    @Override
    public void a(ih var1) {
        if (var1.c() != this.e.h.ap) {
            this.g = false;
            bbm var2 = this.f.Y();
            this.f = new bmw(this, new ahu(0L, var1.e(), false, this.e.f.O().t(), var1.f()), var1.c(), var1.d(), this.e.z);
            this.f.a(var2);
            this.e.a(this.f);
            this.e.h.ap = var1.c();
            this.e.a(new bfa(this));
        }

        this.e.a(var1.c());
        this.e.c.a(var1.e());
    }

    @Override
    public void a(hi var1) {
        ahi var2 = new ahi(this.e.f, null, var1.f(), var1.g(), var1.h(), var1.i(), var1.j());
        var2.a(true);
        this.e.h.v = this.e.h.v + var1.c();
        this.e.h.w = this.e.h.w + var1.d();
        this.e.h.x = this.e.h.x + var1.e();
    }

    @Override
    public void a(hb var1) {
        boy var2 = this.e.h;
        if ("minecraft:container".equals(var1.d())) {
            var2.a(new rb(var1.e(), var1.f()));
            var2.bo.d = var1.c();
        } else if ("minecraft:villager".equals(var1.d())) {
            var2.a(new yu(var2, var1.e()));
            var2.bo.d = var1.c();
        } else if ("EntityHorse".equals(var1.d())) {
            ru var3 = this.f.a(var1.g());
            if (var3 != null && var3 instanceof wh) {
                var2.a((wh)var3, new aad(var1.e(), var1.f()));
                var2.bo.d = var1.c();
            }
        } else if (!var1.h()) {
            var2.a(new bpa(var1.d(), var1.e()));
            var2.bo.d = var1.c();
        } else {
            bpb var4 = new bpb(var1.d(), var1.e(), var1.f());
            var2.a(var4);
            var2.bo.d = var1.c();
        }
    }

    @Override
    public void a(he var1) {
        boy var2 = this.e.h;
        if (var1.c() == -1) {
            var2.bm.b(var1.e());
        } else {
            boolean var3 = false;
            if (this.e.n instanceof bgv) {
                bgv var4 = (bgv)this.e.n;
                var3 = var4.g() != ace.m.a();
            }

            if (var1.c() == 0 && var1.d() >= 36 && var1.d() < 45) {
                ado var5 = var2.bn.a(var1.d()).d();
                if (var1.e() != null && (var5 == null || var5.b < var1.e().b)) {
                    var1.e().c = 5;
                }

                var2.bn.a(var1.d(), var1.e());
            } else if (var1.c() == var2.bo.d && (var1.c() != 0 || !var3)) {
                var2.bo.a(var1.d(), var1.e());
            }
        }
    }

    @Override
    public void a(gz var1) {
        aac var2 = null;
        boy var3 = this.e.h;
        if (var1.c() == 0) {
            var2 = var3.bn;
        } else if (var1.c() == var3.bo.d) {
            var2 = var3.bo;
        }

        if (var2 != null && !var1.e()) {
            this.a(new ji(var1.c(), var1.d(), true));
        }
    }

    @Override
    public void a(hc var1) {
        boy var2 = this.e.h;
        if (var1.c() == 0) {
            var2.bn.a(var1.d());
        } else if (var1.c() == var2.bo.d) {
            var2.bo.a(var1.d());
        }
    }

    @Override
    public void a(hx var1) {
        app var2 = this.f.r(var1.c());
        if (var2 == null) {
            var2 = new aqm();
            var2.a(this.f);
            var2.a(var1.c());
        }

        this.e.h.a(var2);
    }

    @Override
    public void a(iw var1) {
        boolean var2 = false;
        if (this.e.f.e(var1.c())) {
            app var3 = this.e.f.r(var1.c());
            if (var3 instanceof aqm) {
                aqm var4 = (aqm)var3;
                if (var4.a()) {
                    for (int var5 = 0; var5 < 4; var5++) {
                        var4.a[var5] = var1.d()[var5];
                    }

                    var4.f();
                }

                var2 = true;
            }
        }

        if (!var2 && this.e.h != null) {
            this.e.h.a(new gc("Unable to locate sign at " + var1.c().n() + ", " + var1.c().o() + ", " + var1.c().p()));
        }
    }

    @Override
    public void a(gs var1) {
        if (this.e.f.e(var1.c())) {
            app var2 = this.e.f.r(var1.c());
            if (var2 != null) {
                if (var1.d() == 1 && var2 instanceof aqj) {
                    var2.a(var1.e());
                } else if (var1.d() == 2 && var2 instanceof apw) {
                    var2.a(var1.e());
                } else if (var1.d() == 3 && var2 instanceof apo) {
                    var2.a(var1.e());
                } else if (var1.d() == 4 && var2 instanceof aqn) {
                    var2.a(var1.e());
                } else if (var1.d() == 5 && var2 instanceof aqe) {
                    var2.a(var1.e());
                }
            }
        }
    }

    @Override
    public void a(hd var1) {
        boy var2 = this.e.h;
        if (var2.bo != null && var2.bo.d == var1.c()) {
            var2.bo.b(var1.d(), var1.e());
        }
    }

    @Override
    public void a(io var1) {
        ru var2 = this.f.a(var1.d());
        if (var2 != null) {
            var2.c(var1.e(), var1.c());
        }
    }

    @Override
    public void a(ha var1) {
        this.e.h.m();
    }

    @Override
    public void a(gt var1) {
        this.e.f.c(var1.c(), var1.f(), var1.d(), var1.e());
    }

    @Override
    public void a(gr var1) {
        this.e.f.c(var1.c(), var1.d(), var1.e());
    }

    @Override
    public void a(hn var1) {
        for (int var2 = 0; var2 < var1.d(); var2++) {
            int var3 = var1.a(var2);
            int var4 = var1.b(var2);
            this.f.a(var3, var4, true);
            this.f.a(var3 << 4, 0, var4 << 4, (var3 << 4) + 15, 256, (var4 << 4) + 15);
            aqz var5 = this.f.b(var3, var4);
            var5.a(var1.c(var2), var1.e()[var2], var1.f()[var2], true);
            this.f.b(var3 << 4, 0, var4 << 4, (var3 << 4) + 15, 256, (var4 << 4) + 15);
            if (!(this.f.s instanceof art)) {
                var5.l();
            }
        }
    }

    @Override
    public void a(hj var1) {
        boy var2 = this.e.h;
        int var3 = var1.c();
        float var4 = var1.d();
        int var5 = py.d(var4 + 0.5F);
        if (var3 >= 0 && var3 < hj.a.length && hj.a[var3] != null) {
            var2.b(new gd(hj.a[var3]));
        }

        if (var3 == 1) {
            this.f.O().b(true);
            this.f.k(0.0F);
        } else if (var3 == 2) {
            this.f.O().b(false);
            this.f.k(1.0F);
        } else if (var3 == 3) {
            this.e.c.a(ahv.a(var5));
        } else if (var3 == 4) {
            this.e.a(new bfq());
        } else if (var3 == 5) {
            bcr var6 = this.e.u;
            if (var4 == 0.0F) {
                this.e.a(new bej());
            } else if (var4 == 101.0F) {
                this.e.r.b().a(new gd("demo.help.movement", bcr.c(var6.U.i()), bcr.c(var6.V.i()), bcr.c(var6.W.i()), bcr.c(var6.X.i())));
            } else if (var4 == 102.0F) {
                this.e.r.b().a(new gd("demo.help.jump", bcr.c(var6.Y.i())));
            } else if (var4 == 103.0F) {
                this.e.r.b().a(new gd("demo.help.inventory", bcr.c(var6.aa.i())));
            }
        } else if (var3 == 6) {
            this.f.a(var2.s, var2.t + var2.h(), var2.u, "random.successful_hit", 0.18F, 0.45F, false);
        } else if (var3 == 7) {
            this.f.k(var4);
        } else if (var3 == 8) {
            this.f.i(var4);
        }
    }

    @Override
    public void a(hs var1) {
        azr var2 = ads.a(var1.c(), this.e.f);
        var2.a(var1.d());
        this.e.p.i().a(var2);
    }

    @Override
    public void a(ho var1) {
        if (var1.c()) {
            this.e.f.a(var1.d(), var1.f(), var1.e());
        } else {
            this.e.f.b(var1.d(), var1.f(), var1.e());
        }
    }

    @Override
    public void a(gq var1) {
        boolean var2 = false;

        for (Entry var4 : var1.c().entrySet()) {
            oy var5 = (oy)var4.getKey();
            int var6 = (Integer)var4.getValue();
            if (var5.d() && var6 > 0) {
                if (this.j && this.e.h.r().a(var5) == 0) {
                    os var7 = (os)var5;
                    this.e.q.a(var7);
                    this.e.Z().a(new bzm(var7), 0L);
                    if (var5 == ot.f) {
                        this.e.u.G = false;
                        this.e.u.b();
                    }
                }

                var2 = true;
            }

            this.e.h.r().a(this.e.h, var5, var6);
        }

        if (!this.j && !var2 && this.e.u.G) {
            this.e.q.b(ot.f);
        }

        this.j = true;
        if (this.e.n instanceof bgb) {
            ((bgb)this.e.n).g();
        }
    }

    @Override
    public void a(jb var1) {
        ru var2 = this.f.a(var1.d());
        if (var2 instanceof sr) {
            rq var3 = new rq(var1.e(), var1.g(), var1.f());
            var3.b(var1.c());
            ((sr)var2).c(var3);
        }
    }

    @Override
    public void a(hz var1) {
        ru var2 = this.f.a(var1.c);
        sr var3 = var2 instanceof sr ? (sr)var2 : null;
        if (var1.a == ib.b) {
            long var4 = 1000 * var1.d / 20;
            bzn var6 = new bzn(this.e.h, var3);
            this.e.Z().a(var6, 0L - var4, 0L);
        } else if (var1.a == ib.c) {
            ru var7 = this.f.a(var1.b);
            if (var7 instanceof zh) {
                bzo var5 = new bzo((zh)var7, var3);
                var5.a(var1.e);
                this.e.Z().a(var5, 0L);
            }
        }
    }

    @Override
    public void a(gv var1) {
        this.e.f.O().a(var1.d());
        this.e.f.O().e(var1.c());
    }

    @Override
    public void a(ig var1) {
        ru var2 = this.f.a(var1.c());
        if (var2 instanceof sr) {
            ((sr)var2).l(var1.d());
        }
    }

    @Override
    public void a(ic var1) {
        bnb var2 = (bnb)this.h.get(var1.c());
        if (var2 == null && var1.d()) {
            var2 = new bnb(var1.c());
            this.h.put(var1.c(), var2);
            this.a.add(var2);
        }

        if (var2 != null && !var1.d()) {
            this.h.remove(var1.c());
            this.a.remove(var2);
        }

        if (var2 != null && var1.d()) {
            var2.b = var1.e();
        }
    }

    @Override
    public void a(hk var1) {
        this.a(new jp(var1.c()));
    }

    @Override
    public void a(ff var1, ff var2) {
        throw new IllegalStateException("Unexpected protocol change!");
    }

    @Override
    public void a(hy var1) {
        boy var2 = this.e.h;
        var2.bE.b = var1.d();
        var2.bE.d = var1.f();
        var2.bE.a = var1.c();
        var2.bE.c = var1.e();
        var2.bE.a(var1.g());
        var2.bE.b(var1.h());
    }

    @Override
    public void a(gw var1) {
        String[] var2 = var1.c();
        if (this.e.n instanceof bea) {
            bea var3 = (bea)this.e.n;
            var3.a(var2);
        }
    }

    @Override
    public void a(hq var1) {
        this.e.f.a(var1.d(), var1.e(), var1.f(), var1.c(), var1.g(), var1.h(), false);
    }

    @Override
    public void a(hf var1) {
        if ("MC|TrList".equals(var1.c())) {
            ByteBuf var2 = Unpooled.wrappedBuffer(var1.d());

            try {
                int var3 = var2.readInt();
                bfc var4 = this.e.n;
                if (var4 != null && var4 instanceof bhg && var3 == this.e.h.bo.d) {
                    agw var5 = ((bhg)var4).g();
                    agy var6 = agy.b(new fk(var2));
                    var5.a(var6);
                }
            } catch (IOException var10) {
                c.error("Couldn't load trade info", var10);
            } finally {
                var2.release();
            }
        } else if ("MC|Brand".equals(var1.c())) {
            this.e.h.f(new String(var1.d(), Charsets.UTF_8));
        } else if ("MC|RPack".equals(var1.c())) {
            String var12 = new String(var1.d(), Charsets.UTF_8);
            if (this.e.u.r) {
                if (this.e.E() != null && this.e.E().b()) {
                    this.e.R().a(var12);
                } else if (this.e.E() == null || this.e.E().c()) {
                    this.e.a(new bec(new bmt(this, var12), bxe.a("multiplayer.texturePrompt.line1"), bxe.a("multiplayer.texturePrompt.line2"), 0));
                }
            }
        }
    }

    @Override
    public void a(ir var1) {
        bbm var2 = this.f.Y();
        if (var1.e() == 0) {
            bbh var3 = var2.a(var1.c(), bbr.b);
            var3.a(var1.d());
        } else {
            bbh var4 = var2.b(var1.c());
            if (var1.e() == 1) {
                var2.k(var4);
            } else if (var1.e() == 2) {
                var4.a(var1.d());
            }
        }
    }

    @Override
    public void a(it var1) {
        bbm var2 = this.f.Y();
        bbh var3 = var2.b(var1.d());
        if (var1.f() == 0) {
            bbj var4 = var2.a(var1.c(), var3);
            var4.c(var1.e());
        } else if (var1.f() == 1) {
            var2.c(var1.c());
        }
    }

    @Override
    public void a(ik var1) {
        bbm var2 = this.f.Y();
        if (var1.d().length() == 0) {
            var2.a(var1.c(), null);
        } else {
            bbh var3 = var2.b(var1.d());
            var2.a(var1.c(), var3);
        }
    }

    @Override
    public void a(is var1) {
        bbm var2 = this.f.Y();
        bbi var3;
        if (var1.h() == 0) {
            var3 = var2.f(var1.c());
        } else {
            var3 = var2.e(var1.c());
        }

        if (var1.h() == 0 || var1.h() == 2) {
            var3.a(var1.d());
            var3.b(var1.e());
            var3.c(var1.f());
            var3.a(var1.i());
        }

        if (var1.h() == 0 || var1.h() == 3) {
            for (String var5 : var1.g()) {
                var2.a(var5, var1.c());
            }
        }

        if (var1.h() == 4) {
            for (String var7 : var1.g()) {
                var2.a(var7, var3);
            }
        }

        if (var1.h() == 1) {
            var2.d(var3);
        }
    }

    @Override
    public void a(hp var1) {
        if (var1.k() == 0) {
            double var2 = var1.j() * var1.g();
            double var4 = var1.j() * var1.h();
            double var6 = var1.j() * var1.i();

            try {
                this.f.a(var1.c(), var1.d(), var1.e(), var1.f(), var2, var4, var6);
            } catch (Throwable var17) {
                c.warn("Could not spawn particle effect " + var1.c());
            }
        } else {
            for (int var18 = 0; var18 < var1.k(); var18++) {
                double var3 = this.k.nextGaussian() * var1.g();
                double var5 = this.k.nextGaussian() * var1.h();
                double var7 = this.k.nextGaussian() * var1.i();
                double var9 = this.k.nextGaussian() * var1.j();
                double var11 = this.k.nextGaussian() * var1.j();
                double var13 = this.k.nextGaussian() * var1.j();

                try {
                    this.f.a(var1.c(), var1.d() + var3, var1.e() + var5, var1.f() + var7, var9, var11, var13);
                } catch (Throwable var16) {
                    c.warn("Could not spawn particle effect " + var1.c());
                    return;
                }
            }
        }
    }

    @Override
    public void a(iz var1) {
        ru var2 = this.f.a(var1.c());
        if (var2 != null) {
            if (!(var2 instanceof sr)) {
                throw new IllegalStateException("Server tried to update attributes of a non-living entity (actually: " + var2 + ")");
            }

            th var3 = ((sr)var2).bf();

            for (ja var5 : var1.d()) {
                te var6 = var3.a(var5.a());
                if (var6 == null) {
                    var6 = var3.b(new tk(var5.a(), 0.0, Double.MIN_NORMAL, Double.MAX_VALUE));
                }

                var6.a(var5.b());
                var6.d();

                for (tf var8 : var5.c()) {
                    var6.a(var8);
                }
            }
        }
    }

    public fa b() {
        return this.d;
    }
}

