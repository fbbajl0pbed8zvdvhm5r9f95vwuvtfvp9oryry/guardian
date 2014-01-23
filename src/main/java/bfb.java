import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class bfb extends bfc {
    private bfc a;
    private bdl f;
    private final String g;

    public bfb(bfc var1, String var2) {
        this.a = var1;
        this.g = var2;
    }

    @Override
    public void c() {
        this.f.a();
    }

    @Override
    public void t_() {
        Keyboard.enableRepeatEvents(true);
        this.n.clear();
        this.n.add(new bdj(0, this.l / 2 - 100, this.m / 4 + 96 + 12, bxe.a("selectWorld.renameButton")));
        this.n.add(new bdj(1, this.l / 2 - 100, this.m / 4 + 120 + 12, bxe.a("gui.cancel")));
        ban var1 = this.k.d();
        bab var2 = var1.c(this.g);
        String var3 = var2.k();
        this.f = new bdl(this.q, this.l / 2 - 100, 60, 200, 20);
        this.f.b(true);
        this.f.a(var3);
    }

    @Override
    public void b() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 1) {
                this.k.a(this.a);
            } else if (var1.k == 0) {
                ban var2 = this.k.d();
                var2.a(this.g, this.f.b().trim());
                this.k.a(this.a);
            }
        }
    }

    @Override
    protected void a(char var1, int var2) {
        this.f.a(var1, var2);
        ((bdj)this.n.get(0)).l = this.f.b().trim().length() > 0;
        if (var2 == 28 || var2 == 156) {
            this.a((bdj)this.n.get(0));
        }
    }

    @Override
    protected void a(int var1, int var2, int var3) {
        super.a(var1, var2, var3);
        this.f.a(var1, var2, var3);
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.a(this.q, bxe.a("selectWorld.renameTitle"), this.l / 2, 20, 16777215);
        this.b(this.q, bxe.a("selectWorld.enterName"), this.l / 2 - 100, 47, 10526880);
        this.f.f();
        super.a(var1, var2, var3);
    }
}

