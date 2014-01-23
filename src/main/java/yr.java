import java.util.Calendar;
import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class yr extends yh {
    protected static final td a = new tk("zombie.spawnReinforcements", 0.0, 0.0, 1.0).a("Spawn Reinforcements Chance");
    private static final UUID b = UUID.fromString("B9766B59-9566-4402-BC1F-2EE2A276D836");
    private static final tf br = new tf(b, "Baby speed boost", 0.5, 1);
    private final tv bs = new tv(this);
    private int bt;
    private boolean bu = false;
    private float bv = -1.0F;
    private float bw;

    public yr(ahn var1) {
        super(var1);
        this.o().b(true);
        this.e.a(0, new ub(this));
        this.e.a(2, new un(this, zh.class, 1.0, false));
        this.e.a(4, new un(this, yw.class, 1.0, true));
        this.e.a(5, new ur(this, 1.0));
        this.e.a(6, new up(this, 1.0, false));
        this.e.a(7, new va(this, 1.0));
        this.e.a(8, new uk(this, zh.class, 8.0F));
        this.e.a(8, new uz(this));
        this.f.a(1, new vm(this, true));
        this.f.a(2, new vn(this, zh.class, 0, true));
        this.f.a(2, new vn(this, yw.class, 0, false));
        this.a(0.6F, 1.8F);
    }

    @Override
    protected void aF() {
        super.aF();
        this.a(yk.b).a(40.0);
        this.a(yk.d).a(0.23F);
        this.a(yk.e).a(3.0);
        this.bf().b(a).a(this.Z.nextDouble() * 0.1F);
    }

    @Override
    protected void c() {
        super.c();
        this.C().a(12, Byte.valueOf((byte)0));
        this.C().a(13, Byte.valueOf((byte)0));
        this.C().a(14, Byte.valueOf((byte)0));
    }

    @Override
    public int aY() {
        int var1 = super.aY() + 2;
        if (var1 > 20) {
            var1 = 20;
        }

        return var1;
    }

    @Override
    protected boolean bn() {
        return true;
    }

    public boolean ca() {
        return this.bu;
    }

    public void a(boolean var1) {
        if (this.bu != var1) {
            this.bu = var1;
            if (var1) {
                this.e.a(1, this.bs);
            } else {
                this.e.a(this.bs);
            }
        }
    }

    @Override
    public boolean g() {
        return this.C().a(12) == 1;
    }

    @Override
    protected int e(zh var1) {
        if (this.g()) {
            this.d = (int)(this.d * 2.5F);
        }

        return super.e(var1);
    }

    public void i(boolean var1) {
        this.C().b(12, (byte)(var1 ? 1 : 0));
        if (this.o != null && !this.o.C) {
            te var2 = this.a(yk.d);
            var2.b(br);
            if (var1) {
                var2.a(br);
            }
        }

        this.k(var1);
    }

    public boolean cc() {
        return this.C().a(13) == 1;
    }

    public void j(boolean var1) {
        this.C().b(13, (byte)(var1 ? 1 : 0));
    }

    @Override
    public void e() {
        if (this.o.w() && !this.o.C && !this.g()) {
            float var1 = this.c(1.0F);
            if (var1 > 0.5F && this.Z.nextFloat() * 30.0F < (var1 - 0.4F) * 2.0F && this.o.j(new cw(this))) {
                boolean var2 = true;
                ado var3 = this.p(4);
                if (var3 != null) {
                    if (var3.g()) {
                        var3.b(var3.j() + this.Z.nextInt(2));
                        if (var3.j() >= var3.l()) {
                            this.a(var3);
                            this.c(4, null);
                        }
                    }

                    var2 = false;
                }

                if (var2) {
                    this.e(8);
                }
            }
        }

        if (this.an() && this.q() != null && this.m instanceof wf) {
            ((ss)this.m).o().a(this.o().e(), 1.5);
        }

        super.e();
    }

    @Override
    public boolean a(ri var1, float var2) {
        if (!super.a(var1, var2)) {
            return false;
        }

        sr var3 = this.q();
        if (var3 == null && this.bU() instanceof sr) {
            var3 = (sr)this.bU();
        }

        if (var3 == null && var1.j() instanceof sr) {
            var3 = (sr)var1.j();
        }

        if (var3 != null && this.o.aa() == qs.d && this.Z.nextFloat() < this.a(a).e()) {
            int var4 = py.c(this.s);
            int var5 = py.c(this.t);
            int var6 = py.c(this.u);
            yr var7 = new yr(this.o);

            for (int var8 = 0; var8 < 50; var8++) {
                int var9 = var4 + py.a(this.Z, 7, 40) * py.a(this.Z, -1, 1);
                int var10 = var5 + py.a(this.Z, 7, 40) * py.a(this.Z, -1, 1);
                int var11 = var6 + py.a(this.Z, 7, 40) * py.a(this.Z, -1, 1);
                if (ahn.a(this.o, new cw(var9, var10 - 1, var11)) && this.o.l(new cw(var9, var10, var11)) < 10) {
                    var7.b(var9, var10, var11);
                    if (this.o.b(var7.C) && this.o.a(var7, var7.C).isEmpty() && !this.o.d(var7.C)) {
                        this.o.d(var7);
                        var7.d(var3);
                        var7.a((su)null);
                        this.a(a).a(new tf("Zombie reinforcement caller charge", -0.05F, 0));
                        var7.a(a).a(new tf("Zombie reinforcement callee charge", -0.05F, 0));
                        break;
                    }
                }
            }
        }

        return true;
    }

    @Override
    public void m_() {
        if (!this.o.C && this.cd()) {
            int var1 = this.cf();
            this.bt -= var1;
            if (this.bt <= 0) {
                this.ce();
            }
        }

        super.m_();
    }

    @Override
    public boolean o(ru var1) {
        boolean var2 = super.o(var1);
        if (var2) {
            int var3 = this.o.aa().a();
            if (this.bh() == null && this.am() && this.Z.nextFloat() < var3 * 0.3F) {
                var1.e(2 * var3);
            }
        }

        return var2;
    }

    @Override
    protected String v() {
        return "mob.zombie.say";
    }

    @Override
    protected String aV() {
        return "mob.zombie.hurt";
    }

    @Override
    protected String aW() {
        return "mob.zombie.death";
    }

    @Override
    protected void a(cw var1, aju var2) {
        this.a("mob.zombie.step", (float)0.15F, 1.0F);
    }

    @Override
    protected adm w() {
        return adp.bh;
    }

    @Override
    public sv bg() {
        return sv.b;
    }

    @Override
    protected void aX() {
        switch (this.Z.nextInt(3)) {
            case 0:
                this.a(adp.j, 1);
                break;
            case 1:
                this.a(adp.bF, 1);
                break;
            case 2:
                this.a(adp.bG, 1);
        }
    }

    @Override
    protected void bD() {
        super.bD();
        if (this.Z.nextFloat() < (this.o.aa() == qs.d ? 0.05F : 0.01F)) {
            int var1 = this.Z.nextInt(3);
            if (var1 == 0) {
                this.c(0, new ado(adp.l));
            } else {
                this.c(0, new ado(adp.a));
            }
        }
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        if (this.g()) {
            var1.a("IsBaby", true);
        }

        if (this.cc()) {
            var1.a("IsVillager", true);
        }

        var1.a("ConversionTime", this.cd() ? this.bt : -1);
        var1.a("CanBreakDoors", this.ca());
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        if (var1.n("IsBaby")) {
            this.i(true);
        }

        if (var1.n("IsVillager")) {
            this.j(true);
        }

        if (var1.b("ConversionTime", 99) && var1.f("ConversionTime") > -1) {
            this.a(var1.f("ConversionTime"));
        }

        this.a(var1.n("CanBreakDoors"));
    }

    @Override
    public void a(sr var1) {
        super.a(var1);
        if ((this.o.aa() == qs.c || this.o.aa() == qs.d) && var1 instanceof yw) {
            if (this.o.aa() != qs.d && this.Z.nextBoolean()) {
                return;
            }

            yr var2 = new yr(this.o);
            var2.k(var1);
            this.o.e(var1);
            var2.a((su)null);
            var2.j(true);
            if (var1.g()) {
                var2.i(true);
            }

            this.o.d(var2);
            this.o.a(null, 1016, new cw((int)this.s, (int)this.t, (int)this.u), 0);
        }
    }

    @Override
    protected boolean b(ado var1) {
        return var1.b() == adp.aK && this.g() && this.an() ? false : super.b(var1);
    }

    @Override
    public su a(su var1) {
        var1 = super.a(var1);
        float var2 = this.o.b(this.s, this.t, this.u);
        this.h(this.Z.nextFloat() < 0.55F * var2);
        if (var1 == null) {
            var1 = new yt(this, this.o.r.nextFloat() < 0.05F, this.o.r.nextFloat() < 0.05F, null);
        }

        if (var1 instanceof yt) {
            yt var3 = (yt)var1;
            if (var3.b) {
                this.j(true);
            }

            if (var3.a) {
                this.i(true);
                if (this.o.r.nextFloat() < 0.05) {
                    List var4 = this.o.a(wf.class, this.C.b(5.0, 3.0, 5.0), sf.g);
                    if (!var4.isEmpty()) {
                        wf var5 = (wf)var4.get(0);
                        var5.i(true);
                        this.a(var5);
                    }
                } else if (this.o.r.nextFloat() < 0.05) {
                    wf var9 = new wf(this.o);
                    var9.b(this.s, this.t, this.u, this.y, 0.0F);
                    var9.a((su)null);
                    var9.i(true);
                    this.o.d(var9);
                    this.a(var9);
                }
            }
        }

        this.a(this.Z.nextFloat() < var2 * 0.1F);
        this.bD();
        this.bE();
        if (this.p(4) == null) {
            Calendar var7 = this.o.X();
            if (var7.get(2) + 1 == 10 && var7.get(5) == 31 && this.Z.nextFloat() < 0.25F) {
                this.c(4, new ado(this.Z.nextFloat() < 0.1F ? ajz.aP : ajz.aK));
                this.g[4] = 0.0F;
            }
        }

        this.a(yk.c).a(new tf("Random spawn bonus", this.Z.nextDouble() * 0.05F, 0));
        double var8 = this.Z.nextDouble() * 1.5 * this.o.b(this.s, this.t, this.u);
        if (var8 > 1.0) {
            this.a(yk.b).a(new tf("Random zombie-spawn bonus", var8, 2));
        }

        if (this.Z.nextFloat() < var2 * 0.05F) {
            this.a(a).a(new tf("Leader zombie bonus", this.Z.nextDouble() * 0.25 + 0.5, 0));
            this.a(yk.a).a(new tf("Leader zombie bonus", this.Z.nextDouble() * 3.0 + 1.0, 2));
            this.a(true);
        }

        return var1;
    }

    @Override
    public boolean a(zh var1) {
        ado var2 = var1.bG();
        if (var2 != null && var2.b() == adp.ao && var2.k() == 0 && this.cc() && this.a(rp.t)) {
            if (!var1.bE.d) {
                var2.b--;
            }

            if (var2.b <= 0) {
                var1.bm.a(var1.bm.c, null);
            }

            if (!this.o.C) {
                this.a(this.Z.nextInt(2401) + 3600);
            }

            return true;
        } else {
            return false;
        }
    }

    protected void a(int var1) {
        this.bt = var1;
        this.C().b(14, (byte)1);
        this.m(rp.t.H);
        this.c(new rq(rp.g.H, var1, Math.min(this.o.aa().a() - 1, 0)));
        this.o.a(this, (byte)16);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(byte var1) {
        if (var1 == 16) {
            this.o.a(this.s + 0.5, this.t + 0.5, this.u + 0.5, "mob.zombie.remedy", 1.0F + this.Z.nextFloat(), this.Z.nextFloat() * 0.7F + 0.3F, false);
        } else {
            super.a(var1);
        }
    }

    @Override
    protected boolean x() {
        return !this.cd();
    }

    public boolean cd() {
        return this.C().a(14) == 1;
    }

    protected void ce() {
        yw var1 = new yw(this.o);
        var1.k(this);
        var1.a((su)null);
        var1.ce();
        if (this.g()) {
            var1.b(-24000);
        }

        this.o.e(this);
        this.o.d(var1);
        var1.c(new rq(rp.k.H, 200, 0));
        this.o.a(null, 1017, new cw((int)this.s, (int)this.t, (int)this.u), 0);
    }

    protected int cf() {
        int var1 = 1;
        if (this.Z.nextFloat() < 0.01F) {
            int var2 = 0;

            for (int var3 = (int)this.s - 4; var3 < (int)this.s + 4 && var2 < 14; var3++) {
                for (int var4 = (int)this.t - 4; var4 < (int)this.t + 4 && var2 < 14; var4++) {
                    for (int var5 = (int)this.u - 4; var5 < (int)this.u + 4 && var2 < 14; var5++) {
                        aju var6 = this.o.c(new cw(var3, var4, var5));
                        if (var6 == ajz.aY || var6 == ajz.C) {
                            if (this.Z.nextFloat() < 0.3F) {
                                var1++;
                            }

                            var2++;
                        }
                    }
                }
            }
        }

        return var1;
    }

    public void k(boolean var1) {
        this.a(var1 ? 0.5F : 1.0F);
    }

    @Override
    protected final void a(float var1, float var2) {
        boolean var3 = this.bv > 0.0F && this.bw > 0.0F;
        this.bv = var1;
        this.bw = var2;
        if (!var3) {
            this.a(1.0F);
        }
    }

    protected final void a(float var1) {
        super.a((float)(this.bv * var1), this.bw * var1);
    }
}

