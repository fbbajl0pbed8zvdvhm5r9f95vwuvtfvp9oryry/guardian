import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class bjj extends bjl {
    private static final Logger a = LogManager.getLogger();
    private bfc f;
    private car g;
    private bdl h;
    private final int i = 1;
    private final int r = 2;
    private static int s = 3;
    private cba t;
    private bdj u;

    public bjj(bfc var1, car var2) {
        this.f = var1;
        this.g = var2;
    }

    @Override
    public void c() {
        this.h.a();
    }

    @Override
    public void t_() {
        Keyboard.enableRepeatEvents(true);
        this.n.clear();
        this.n.add(this.u = new bdj(1, this.l / 2 - 100, this.m / 4 + 120 + 12, 97, 20, bxe.a("mco.configure.world.buttons.reset")));
        this.n.add(new bdj(2, this.l / 2 + 5, this.m / 4 + 120 + 12, 97, 20, bxe.a("gui.cancel")));
        this.h = new bdl(this.q, this.l / 2 - 100, 99, 200, 20);
        this.h.b(true);
        this.h.f(32);
        this.h.a("");
        if (this.t == null) {
            this.n.add(new bdj(s, this.l / 2 - 100, 125, 200, 20, bxe.a("mco.template.default.name")));
        } else {
            this.h.a("");
            this.h.c(false);
            this.h.b(false);
            this.n.add(new bdj(s, this.l / 2 - 100, 125, 200, 20, bxe.a("mco.template.name") + ": " + this.t.b));
        }
    }

    @Override
    public void b() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void a(char var1, int var2) {
        this.h.a(var1, var2);
        if (var2 == 28 || var2 == 156) {
            this.a(this.u);
        }
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 2) {
                this.k.a(this.f);
            } else if (var1.k == 1) {
                String var2 = bxe.a("mco.configure.world.reset.question.line1");
                String var3 = bxe.a("mco.configure.world.reset.question.line2");
                this.k.a(new bhz(this, bia.a, var2, var3, 1));
            } else if (var1.k == s) {
                this.k.a(new bie(this, this.t));
            }
        }
    }

    @Override
    public void a(boolean var1, int var2) {
        if (var1 && var2 == 1) {
            this.h();
        } else {
            this.k.a(this);
        }
    }

    private void h() {
        bjk var1 = new bjk(this, this.g.a, this.h.b(), this.t);
        bib var2 = new bib(this.k, this.f, var1);
        var2.g();
        this.k.a(var2);
    }

    @Override
    protected void a(int var1, int var2, int var3) {
        super.a(var1, var2, var3);
        this.h.a(var1, var2, var3);
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.a(this.q, bxe.a("mco.reset.world.title"), this.l / 2, 17, 16777215);
        this.a(this.q, bxe.a("mco.reset.world.warning"), this.l / 2, 56, 16711680);
        this.b(this.q, bxe.a("mco.reset.world.seed"), this.l / 2 - 100, 86, 10526880);
        this.h.f();
        super.a(var1, var2, (float)var3);
    }

    void a(cba var1) {
        this.t = var1;
    }
}

