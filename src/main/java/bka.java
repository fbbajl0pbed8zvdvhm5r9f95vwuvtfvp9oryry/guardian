import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bka extends bfc {
    private final bfc a;
    private String f;
    private bkb g;

    public bka(bfc var1) {
        this.a = var1;
    }

    @Override
    public void t_() {
        this.f = bxe.a("options.stream.ingest.title");
        this.g = new bkb(this);
        if (!this.k.Z().z()) {
            this.k.Z().x();
        }

        this.n.add(new bdj(1, this.l / 2 - 155, this.m - 24 - 6, 150, 20, bxe.a("gui.done")));
        this.n.add(new bdj(2, this.l / 2 + 5, this.m - 24 - 6, 150, 20, bxe.a("options.stream.ingest.reset")));
    }

    @Override
    public void b() {
        if (this.k.Z().z()) {
            this.k.Z().y().l();
        }
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 1) {
                this.k.a(this.a);
            } else {
                this.k.u.Q = "";
                this.k.u.b();
            }
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.g.a(var1, var2, var3);
        this.a(this.q, this.f, this.l / 2, 20, 16777215);
        super.a(var1, var2, var3);
    }
}

