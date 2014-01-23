import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bes extends bfc {
    private static final bcu[] f = new bcu[]{bcu.c};
    private final bfc g;
    private final bcr h;
    private bdj i;
    private bdp r;
    protected String a = "Options";

    public bes(bfc var1, bcr var2) {
        this.g = var1;
        this.h = var2;
    }

    @Override
    public void t_() {
        int var1 = 0;
        this.a = bxe.a("options.title");

        for (bcu var5 : f) {
            if (var5.a()) {
                this.n.add(new bdx(var5.c(), this.l / 2 - 155 + var1 % 2 * 160, this.m / 6 - 12 + 24 * (var1 >> 1), var5));
            } else {
                bdt var6 = new bdt(var5.c(), this.l / 2 - 155 + var1 % 2 * 160, this.m / 6 - 12 + 24 * (var1 >> 1), var5, this.h.c(var5));
                this.n.add(var6);
            }

            var1++;
        }

        if (this.k.f != null) {
            qs var7 = this.k.f.aa();
            this.i = new bdj(108, this.l / 2 - 155 + var1 % 2 * 160, this.m / 6 - 12 + 24 * (var1 >> 1), 150, 20, this.a(var7));
            this.n.add(this.i);
            if (this.k.G() && !this.k.f.O().t()) {
                this.i.a(this.i.b() - 20);
                this.r = new bdp(109, this.i.h + this.i.b(), this.i.i);
                this.n.add(this.r);
                this.r.b(this.k.f.O().z());
                this.r.l = !this.r.c();
                this.i.l = !this.r.c();
            } else {
                this.i.l = false;
            }
        }

        this.n.add(new bdj(110, this.l / 2 - 155, this.m / 6 + 48 - 6, 150, 20, bxe.a("options.skinCustomisation")));
        this.n.add(new bet(this, 8675309, this.l / 2 + 5, this.m / 6 + 48 - 6, 150, 20, "Super Secret Settings..."));
        this.n.add(new bdj(106, this.l / 2 - 155, this.m / 6 + 72 - 6, 150, 20, bxe.a("options.sounds")));
        this.n.add(new bdj(107, this.l / 2 + 5, this.m / 6 + 72 - 6, 150, 20, bxe.a("options.stream")));
        this.n.add(new bdj(101, this.l / 2 - 155, this.m / 6 + 96 - 6, 150, 20, bxe.a("options.video")));
        this.n.add(new bdj(100, this.l / 2 + 5, this.m / 6 + 96 - 6, 150, 20, bxe.a("options.controls")));
        this.n.add(new bdj(102, this.l / 2 - 155, this.m / 6 + 120 - 6, 150, 20, bxe.a("options.language")));
        this.n.add(new bdj(103, this.l / 2 + 5, this.m / 6 + 120 - 6, 150, 20, bxe.a("options.multiplayer.title")));
        this.n.add(new bdj(105, this.l / 2 - 155, this.m / 6 + 144 - 6, 150, 20, bxe.a("options.resourcepack")));
        this.n.add(new bdj(104, this.l / 2 + 5, this.m / 6 + 144 - 6, 150, 20, bxe.a("options.snooper.view")));
        this.n.add(new bdj(200, this.l / 2 - 100, this.m / 6 + 168, bxe.a("gui.done")));
    }

    public String a(qs var1) {
        gc var2 = new gc("");
        var2.a(new gd("options.difficulty"));
        var2.a(": ");
        var2.a(new gd(var1.b()));
        return var2.d();
    }

    @Override
    public void a(boolean var1, int var2) {
        this.k.a(this);
        if (var2 == 109 && var1 && this.k.f != null) {
            this.k.f.O().e(true);
            this.r.b(true);
            this.r.l = false;
            this.i.l = false;
        }
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k < 100 && var1 instanceof bdt) {
                bcu var2 = ((bdt)var1).c();
                this.h.a(var2, 1);
                var1.j = this.h.c(bcu.a(var1.k));
            }

            if (var1.k == 108) {
                this.k.f.O().a(qs.a(this.k.f.aa().a() + 1));
                this.i.j = this.a(this.k.f.aa());
            }

            if (var1.k == 109) {
                this.k.a(new bec(this, new gd("difficulty.lock.title").d(), new gd("difficulty.lock.question", new gd(this.k.f.O().y().b())).d(), 109));
            }

            if (var1.k == 110) {
                this.k.u.b();
                this.k.a(new bfg(this));
            }

            if (var1.k == 8675309) {
                this.k.p.c();
            }

            if (var1.k == 101) {
                this.k.u.b();
                this.k.a(new bfp(this, this.h));
            }

            if (var1.k == 100) {
                this.k.u.b();
                this.k.a(new bgg(this, this.h));
            }

            if (var1.k == 102) {
                this.k.u.b();
                this.k.a(new bep(this, this.h, this.k.S()));
            }

            if (var1.k == 103) {
                this.k.u.b();
                this.k.a(new bdz(this, this.h));
            }

            if (var1.k == 104) {
                this.k.u.b();
                this.k.a(new bfj(this, this.h));
            }

            if (var1.k == 200) {
                this.k.u.b();
                this.k.a(this.g);
            }

            if (var1.k == 105) {
                this.k.u.b();
                this.k.a(new bjt(this));
            }

            if (var1.k == 106) {
                this.k.u.b();
                this.k.a(new bfl(this, this.h));
            }

            if (var1.k == 107) {
                this.k.u.b();
                cac var3 = this.k.Z();
                if (var3.l() && var3.D()) {
                    this.k.a(new bkc(this, this.h));
                } else {
                    bkd.a(this);
                }
            }
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.a(this.q, this.a, this.l / 2, 15, 16777215);
        super.a(var1, var2, var3);
    }
}

