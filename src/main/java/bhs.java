import com.google.common.collect.Lists;
import java.util.Collections;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class bhs extends bjl {
    private static final Logger a = LogManager.getLogger();
    private bfc f;
    private bdl g;
    private String h;
    private static int i = 0;
    private static int r = 1;
    private static int s = 2;
    private boolean t;
    private String u = "You must enter a name!";
    private cba v;

    public bhs(bfc var1) {
        this.n = Collections.synchronizedList(Lists.newArrayList());
        this.f = var1;
    }

    @Override
    public void c() {
        this.g.a();
        this.h = this.g.b();
    }

    @Override
    public void t_() {
        Keyboard.enableRepeatEvents(true);
        this.n.clear();
        this.n.add(new bdj(i, this.l / 2 - 100, this.m / 4 + 120 + 17, 97, 20, bxe.a("mco.create.world")));
        this.n.add(new bdj(r, this.l / 2 + 5, this.m / 4 + 120 + 17, 95, 20, bxe.a("gui.cancel")));
        this.g = new bdl(this.q, this.l / 2 - 100, 65, 200, 20);
        this.g.b(true);
        if (this.h != null) {
            this.g.a(this.h);
        }

        if (this.v == null) {
            this.n.add(new bdj(s, this.l / 2 - 100, 107, 200, 20, bxe.a("mco.template.default.name")));
        } else {
            this.n.add(new bdj(s, this.l / 2 - 100, 107, 200, 20, bxe.a("mco.template.name") + ": " + this.v.b));
        }
    }

    @Override
    public void b() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == r) {
                this.k.a(this.f);
            } else if (var1.k == i) {
                this.h();
            } else if (var1.k == s) {
                this.k.a(new bie(this, this.v));
            }
        }
    }

    private void h() {
        if (this.i()) {
            bht var1 = new bht(this, this.g.b(), this.v);
            bib var2 = new bib(this.k, this.f, var1);
            var2.g();
            this.k.a(var2);
        }
    }

    private boolean i() {
        this.t = this.g.b() == null || this.g.b().trim().equals("");
        return !this.t;
    }

    @Override
    protected void a(char var1, int var2) {
        this.g.a(var1, var2);
        if (var2 == 15) {
            this.g.b(!this.g.l());
        }

        if (var2 == 28 || var2 == 156) {
            this.a((bdj)this.n.get(0));
        }
    }

    @Override
    protected void a(int var1, int var2, int var3) {
        super.a(var1, var2, var3);
        this.g.a(var1, var2, var3);
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.a(this.q, bxe.a("mco.selectServer.create"), this.l / 2, 11, 16777215);
        this.b(this.q, bxe.a("mco.configure.world.name"), this.l / 2 - 100, 52, 10526880);
        if (this.t) {
            this.a(this.q, this.u, this.l / 2, 167, 16711680);
        }

        this.g.f();
        super.a(var1, var2, (float)var3);
    }

    public void a(cba var1) {
        this.v = var1;
    }
}

