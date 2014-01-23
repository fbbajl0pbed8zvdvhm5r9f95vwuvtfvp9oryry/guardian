import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class bek extends bfc {
    private final bfc a;
    private final bnd f;
    private bdl g;

    public bek(bfc var1, bnd var2) {
        this.a = var1;
        this.f = var2;
    }

    @Override
    public void c() {
        this.g.a();
    }

    @Override
    public void t_() {
        Keyboard.enableRepeatEvents(true);
        this.n.clear();
        this.n.add(new bdj(0, this.l / 2 - 100, this.m / 4 + 96 + 12, bxe.a("selectServer.select")));
        this.n.add(new bdj(1, this.l / 2 - 100, this.m / 4 + 120 + 12, bxe.a("gui.cancel")));
        this.g = new bdl(this.q, this.l / 2 - 100, 116, 200, 20);
        this.g.f(128);
        this.g.b(true);
        this.g.a(this.k.u.az);
        ((bdj)this.n.get(0)).l = this.g.b().length() > 0 && this.g.b().split(":").length > 0;
    }

    @Override
    public void b() {
        Keyboard.enableRepeatEvents(false);
        this.k.u.az = this.g.b();
        this.k.u.b();
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 1) {
                this.a.a(false, 0);
            } else if (var1.k == 0) {
                this.f.b = this.g.b();
                this.a.a(true, 0);
            }
        }
    }

    @Override
    protected void a(char var1, int var2) {
        if (this.g.a(var1, var2)) {
            ((bdj)this.n.get(0)).l = this.g.b().length() > 0 && this.g.b().split(":").length > 0;
        } else if (var2 == 28 || var2 == 156) {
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
        this.a(this.q, bxe.a("selectServer.direct"), this.l / 2, 20, 16777215);
        this.b(this.q, bxe.a("addServer.enterIp"), this.l / 2 - 100, 100, 10526880);
        this.g.f();
        super.a(var1, var2, var3);
    }
}

