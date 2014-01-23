import java.io.UnsupportedEncodingException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class bhv extends bfc {
    private static final Logger a = LogManager.getLogger();
    private bfc f;
    private bfc g;
    private bdl h;
    private bdl i;
    private car r;
    private bdj s;
    private int t;
    private int u;
    private int v;
    private bio w;

    public bhv(bfc var1, bfc var2, car var3) {
        this.f = var1;
        this.g = var2;
        this.r = var3;
    }

    @Override
    public void c() {
        this.i.a();
        this.h.a();
    }

    @Override
    public void t_() {
        this.t = this.l / 4;
        this.u = this.l / 4 - 2;
        this.v = this.l / 2 + 4;
        Keyboard.enableRepeatEvents(true);
        this.n.clear();
        this.n.add(this.s = new bdj(0, this.t, this.m / 4 + 120 + 22, this.u, 20, bxe.a("mco.configure.world.buttons.done")));
        this.n.add(new bdj(1, this.v, this.m / 4 + 120 + 22, this.u, 20, bxe.a("gui.cancel")));
        this.i = new bdl(this.q, this.t, 56, 212, 20);
        this.i.b(true);
        this.i.f(32);
        this.i.a(this.r.b());
        this.h = new bdl(this.q, this.t, 96, 212, 20);
        this.h.f(32);
        this.h.a(this.r.a());
        this.w = new bio(this.l, this.m, this.t, 122, this.r.i, this.r.j);
        this.n.addAll(this.w.a);
    }

    @Override
    public void b() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 1) {
                this.k.a(this.f);
            } else if (var1.k == 0) {
                this.g();
            } else if (var1.k == 2) {
                this.k.a(new bjj(this, this.r));
            } else {
                this.w.a(var1);
            }
        }
    }

    private void g() {
        bda var1 = this.k.M();
        cai var2 = new cai(var1.a(), var1.c(), "14w04a", bby.B().O());

        try {
            String var3 = this.h.b() != null && !this.h.b().trim().equals("") ? this.h.b() : null;
            var2.a(this.r.a, this.i.b(), var3, this.w.e, this.w.f);
            this.r.a(this.i.b());
            this.r.b(this.h.b());
            this.r.i = this.w.e;
            this.r.j = this.w.f;
            this.k.a(new bhq(this.g, this.r));
        } catch (cbd var4) {
            a.error("Couldn't edit world");
            this.k.a(new bjb(var4, this));
        } catch (UnsupportedEncodingException var5) {
            a.error("Couldn't edit world");
        }
    }

    @Override
    protected void a(char var1, int var2) {
        this.i.a(var1, var2);
        this.h.a(var1, var2);
        if (var2 == 15) {
            this.i.b(!this.i.l());
            this.h.b(!this.h.l());
        }

        if (var2 == 28 || var2 == 156) {
            this.g();
        }

        this.s.l = this.i.b() != null && !this.i.b().trim().equals("");
    }

    @Override
    protected void a(int var1, int var2, int var3) {
        super.a(var1, var2, var3);
        this.h.a(var1, var2, var3);
        this.i.a(var1, var2, var3);
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.a(this.q, bxe.a("mco.configure.world.edit.title"), this.l / 2, 17, 16777215);
        this.b(this.q, bxe.a("mco.configure.world.name"), this.t, 43, 10526880);
        this.b(this.q, bxe.a("mco.configure.world.description"), this.t, 84, 10526880);
        this.i.f();
        this.h.f();
        this.w.a(this, this.q);
        super.a(var1, var2, var3);
    }
}

