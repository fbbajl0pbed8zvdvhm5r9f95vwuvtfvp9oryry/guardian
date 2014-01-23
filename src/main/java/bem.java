import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class bem extends bfc {
    private bfc a;
    private bdl f;
    private bdl g;
    private bnd h;

    public bem(bfc var1, bnd var2) {
        this.a = var1;
        this.h = var2;
    }

    @Override
    public void c() {
        this.g.a();
        this.f.a();
    }

    @Override
    public void t_() {
        Keyboard.enableRepeatEvents(true);
        this.n.clear();
        this.n.add(new bdj(0, this.l / 2 - 100, this.m / 4 + 96 + 12, bxe.a("addServer.add")));
        this.n.add(new bdj(1, this.l / 2 - 100, this.m / 4 + 120 + 12, bxe.a("gui.cancel")));
        this.g = new bdl(this.q, this.l / 2 - 100, 66, 200, 20);
        this.g.b(true);
        this.g.a(this.h.a);
        this.f = new bdl(this.q, this.l / 2 - 100, 106, 200, 20);
        this.f.f(128);
        this.f.a(this.h.b);
        ((bdj)this.n.get(0)).l = this.f.b().length() > 0 && this.f.b().split(":").length > 0 && this.g.b().length() > 0;
    }

    @Override
    public void b() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 1) {
                this.a.a(false, 0);
            } else if (var1.k == 0) {
                this.h.a = this.g.b();
                this.h.b = this.f.b();
                this.a.a(true, 0);
            }
        }
    }

    @Override
    protected void a(char var1, int var2) {
        this.g.a(var1, var2);
        this.f.a(var1, var2);
        if (var2 == 15) {
            this.g.b(!this.g.l());
            this.f.b(!this.f.l());
        }

        if (var2 == 28 || var2 == 156) {
            this.a((bdj)this.n.get(0));
        }

        ((bdj)this.n.get(0)).l = this.f.b().length() > 0 && this.f.b().split(":").length > 0 && this.g.b().length() > 0;
    }

    @Override
    protected void a(int var1, int var2, int var3) {
        super.a(var1, var2, var3);
        this.f.a(var1, var2, var3);
        this.g.a(var1, var2, var3);
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.a(this.q, bxe.a("addServer.title"), this.l / 2, 17, 16777215);
        this.b(this.q, bxe.a("addServer.enterName"), this.l / 2 - 100, 53, 10526880);
        this.b(this.q, bxe.a("addServer.enterIp"), this.l / 2 - 100, 94, 10526880);
        this.g.f();
        this.f.f();
        super.a(var1, var2, var3);
    }
}

