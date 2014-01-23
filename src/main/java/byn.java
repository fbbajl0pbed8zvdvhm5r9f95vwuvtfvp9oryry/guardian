import java.io.File;
import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class byn extends MinecraftServer {
    private static final Logger h = LogManager.getLogger();
    private final bby i;
    private final ahu j;
    private boolean k;
    private boolean l;
    private byu m;

    public byn(bby var1, String var2, String var3, ahu var4) {
        super(new File(var1.w, "saves"), var1.O());
        this.j(var1.M().c());
        this.k(var2);
        this.l(var3);
        this.b(var1.u());
        this.c(var4.c());
        this.c(256);
        this.a(new bym(this));
        this.i = var1;
        this.j = this.Q() ? nd.a : var4;
    }

    @Override
    protected void a(String var1, String var2, long var3, ahx var5, String var6) {
        this.a(var1);
        this.b = new nm[3];
        this.g = new long[this.b.length][100];
        bal var7 = this.R().a(var1, true);
        bab var8 = var7.d();
        if (var8 == null) {
            var8 = new bab(this.j, var2);
        } else {
            var8.a(var2);
        }

        for (int var9 = 0; var9 < this.b.length; var9++) {
            byte var10 = 0;
            if (var9 == 1) {
                var10 = -1;
            }

            if (var9 == 2) {
                var10 = 1;
            }

            if (var9 == 0) {
                if (this.Q()) {
                    this.b[var9] = (nm)new nd(this, var7, var8, var10, this.a).b();
                } else {
                    this.b[var9] = (nm)new nm(this, var7, var8, var10, this.a).b();
                }

                this.b[var9].a(this.j);
            } else {
                this.b[var9] = (nm)new nf(this, var7, var10, this.b[0], this.a).b();
            }

            this.b[var9].a(new ni(this, this.b[var9]));
            this.ag().a(this.b);
        }

        if (this.b[0].O().y() == null) {
            this.a(this.i.u.au);
        }

        this.h();
    }

    @Override
    protected boolean f() {
        h.info("Starting integrated minecraft server version 14w04a");
        this.d(false);
        this.e(true);
        this.f(true);
        this.g(true);
        this.h(true);
        h.info("Generating keypair");
        this.a(pk.b());
        this.a(this.N(), this.O(), this.j.d(), this.j.h(), this.j.j());
        this.n(this.L() + " - " + this.b[0].O().k());
        return true;
    }

    @Override
    protected void u() {
        boolean var1 = this.k;
        this.k = bby.B().v() != null && bby.B().W();
        if (!var1 && this.k) {
            h.info("Saving and pausing game...");
            this.ag().g();
            this.a(false);
        }

        if (!this.k) {
            super.u();
            if (this.i.u.c != this.ag().o()) {
                h.info("Changing view distance to {}, from {}", this.i.u.c, this.ag().o());
                this.ag().a(this.i.u.c);
            }

            if (this.i.f != null) {
                bab var2 = this.b[0].O();
                bab var3 = this.i.f.O();
                if (!var2.z() && var3.y() != var2.y()) {
                    h.info("Changing difficulty to {}, from {}", var3.y(), var2.y());
                    this.a(var3.y());
                } else if (var3.z() && !var2.z()) {
                    h.info("Locking difficulty to {}", new Object[]{var3.y()});

                    for (nm var7 : this.b) {
                        if (var7 != null) {
                            var7.O().e(true);
                        }
                    }
                }
            }
        }
    }

    @Override
    public boolean i() {
        return false;
    }

    @Override
    public ahv j() {
        return this.j.e();
    }

    @Override
    public qs k() {
        return this.i.f.O().y();
    }

    @Override
    public boolean l() {
        return this.j.f();
    }

    @Override
    protected File s() {
        return this.i.w;
    }

    @Override
    public boolean W() {
        return false;
    }

    @Override
    protected void a(b var1) {
        this.i.a(var1);
    }

    @Override
    public b b(b var1) {
        var1 = super.b(var1);
        var1.g().a("Type", new byo(this));
        var1.g().a("Is Modded", new byp(this));
        return var1;
    }

    @Override
    public void a(qs var1) {
        super.a(var1);
        if (this.i.f != null) {
            this.i.f.O().a(var1);
        }
    }

    @Override
    public void a(rc var1) {
        super.a(var1);
        var1.a("snooper_partner", this.i.J().f());
    }

    @Override
    public boolean V() {
        return bby.B().V();
    }

    @Override
    public String a(ahv var1, boolean var2) {
        try {
            int var3 = -1;

            try {
                var3 = pm.a();
            } catch (IOException var5) {
            }

            if (var3 <= 0) {
                var3 = 25564;
            }

            this.ah().a(null, var3);
            h.info("Started on " + var3);
            this.l = true;
            this.m = new byu(this.ad(), var3 + "");
            this.m.start();
            this.ag().a(var1);
            this.ag().b(var2);
            return var3 + "";
        } catch (IOException var6) {
            return null;
        }
    }

    @Override
    public void o() {
        super.o();
        if (this.m != null) {
            this.m.interrupt();
            this.m = null;
        }
    }

    @Override
    public void r() {
        super.r();
        if (this.m != null) {
            this.m.interrupt();
            this.m = null;
        }
    }

    public boolean a() {
        return this.l;
    }

    @Override
    public void a(ahv var1) {
        this.ag().a(var1);
    }

    @Override
    public boolean ac() {
        return true;
    }

    @Override
    public int m() {
        return 4;
    }
}

