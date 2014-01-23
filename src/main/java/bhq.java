import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class bhq extends bfc {
    private static final Logger a = LogManager.getLogger();
    private final bfc f;
    private car g;
    private bhr h;
    private int i;
    private int r;
    private int s;
    private int t = -1;
    private String u;
    private bdj v;
    private bdj w;
    private bdj x;
    private bdj y;
    private bdj z;
    private bdj A;
    private bdj B;
    private bdj C;
    private boolean D;

    public bhq(bfc var1, car var2) {
        this.f = var1;
        this.g = var2;
    }

    @Override
    public void c() {
    }

    @Override
    public void t_() {
        this.i = this.l / 2 - 150;
        this.r = 150;
        this.s = this.l / 2 + 2;
        Keyboard.enableRepeatEvents(true);
        this.n.clear();
        if (this.g.d.equals("CLOSED")) {
            this.n.add(this.v = new bdj(0, this.i, this.a(12), this.r - 8, 20, bxe.a("mco.configure.world.buttons.open")));
            this.v.l = !this.g.h;
        } else {
            this.n.add(this.w = new bdj(1, this.i, this.a(12), this.r - 8, 20, bxe.a("mco.configure.world.buttons.close")));
            this.w.l = !this.g.h;
        }

        this.n.add(this.B = new bdj(7, this.s, this.a(7), this.r, 20, bxe.a("mco.configure.world.buttons.subscription")));
        this.n.add(this.x = new bdj(5, this.s, this.a(3), this.r, 20, bxe.a("mco.configure.world.buttons.edit")));
        this.n.add(this.C = new bdj(8, this.s, this.a(5), this.r / 2 - 2, 20, bxe.a("mco.configure.world.buttons.backup")));
        this.n.add(this.y = new bdj(6, this.s + this.r / 2 + 3, this.a(5), this.r / 2 - 2, 20, bxe.a("mco.configure.world.buttons.reset")));
        this.n.add(this.z = new bdj(4, this.i, this.a(10), this.r / 2 - 5, 20, bxe.a("mco.configure.world.buttons.invite")));
        this.n.add(this.A = new bdj(3, this.i + this.r / 2 - 3, this.a(10), this.r / 2 - 5, 20, bxe.a("mco.configure.world.buttons.uninvite")));
        this.n.add(new bdj(10, this.s + this.r / 2 + 2, this.a(12), this.r / 2 - 2, 20, bxe.a("gui.back")));
        this.h = new bhr(this);
        this.x.l = !this.g.h;
        this.y.l = !this.g.h;
        this.z.l = !this.g.h;
        this.A.l = !this.g.h && this.t >= 0;
    }

    private int a(int var1) {
        return 40 + var1 * 13;
    }

    @Override
    public void b() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 10) {
                if (this.D) {
                    ((bik)this.f).h();
                }

                this.k.a(this.f);
            } else if (var1.k == 5) {
                this.k.a(new bhv(this, this.f, this.g));
            } else if (var1.k == 1) {
                String var2 = bxe.a("mco.configure.world.close.question.line1");
                String var3 = bxe.a("mco.configure.world.close.question.line2");
                this.k.a(new bhz(this, bia.b, var2, var3, 1));
            } else if (var1.k == 0) {
                this.g();
            } else if (var1.k == 4) {
                this.k.a(new bhy(this.f, this, this.g));
            } else if (var1.k == 3) {
                this.i();
            } else if (var1.k == 6) {
                this.k.a(new bjj(this, this.g));
            } else if (var1.k == 7) {
                this.k.a(new bjm(this, this.g));
            } else if (var1.k == 8) {
                this.k.a(new bhj(this, this.g.a, this.g.h));
            }
        }
    }

    private void g() {
        bda var1 = this.k.M();
        cai var2 = new cai(var1.a(), var1.c(), "14w04a", bby.B().O());

        try {
            Boolean var3 = var2.e(this.g.a);
            if (var3) {
                this.D = true;
                this.g.d = "OPEN";
                this.t_();
            }
        } catch (cbd var4) {
            a.error("Couldn't open world");
        } catch (IOException var5) {
            a.error("Could not parse response opening world");
        }
    }

    private void h() {
        bda var1 = this.k.M();
        cai var2 = new cai(var1.a(), var1.c(), "14w04a", bby.B().O());

        try {
            boolean var3 = var2.f(this.g.a);
            if (var3) {
                this.D = true;
                this.g.d = "CLOSED";
                this.t_();
            }
        } catch (cbd var4) {
            a.error("Couldn't close world");
        } catch (IOException var5) {
            a.error("Could not parse response closing world");
        }
    }

    private void i() {
        if (this.t >= 0 && this.t < this.g.f.size()) {
            this.u = (String)this.g.f.get(this.t);
            bec var1 = new bec(this, "Question", bxe.a("mco.configure.world.uninvite.question") + " '" + this.u + "'", 3);
            this.k.a(var1);
        }
    }

    @Override
    public void a(boolean var1, int var2) {
        if (var2 == 3) {
            if (var1) {
                bda var3 = this.k.M();
                cai var4 = new cai(var3.a(), var3.c(), "14w04a", bby.B().O());

                try {
                    var4.a(this.g.a, this.u);
                } catch (cbd var6) {
                    a.error("Couldn't uninvite user");
                }

                this.d(this.t);
                this.A.l = false;
            }

            this.k.a(new bhq(this.f, this.g));
        }

        if (var2 == 1) {
            if (var1) {
                this.h();
            }

            this.k.a(this);
        }
    }

    private void d(int var1) {
        this.g.f.remove(var1);
    }

    @Override
    protected void a(char var1, int var2) {
    }

    @Override
    protected void a(int var1, int var2, int var3) {
        super.a(var1, var2, var3);
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.h.a(var1, var2, var3);
        this.a(this.q, bxe.a("mco.configure.world.title"), this.l / 2, 17, 16777215);
        this.a(this.q, this.g.b(), this.l / 2, 30, 8388479);
        this.b(this.q, bxe.a("mco.configure.world.status"), this.s, this.a(1), 10526880);
        this.b(this.q, this.p(), this.s, this.a(2), 16777215);
        this.b(this.q, bxe.a("mco.configure.world.invited"), this.i, this.a(1), 10526880);
        super.a(var1, var2, var3);
    }

    private String p() {
        if (this.g.h) {
            return "Expired";
        }

        String var1 = this.g.d.toLowerCase();
        return Character.toUpperCase(var1.charAt(0)) + var1.substring(1);
    }
}

