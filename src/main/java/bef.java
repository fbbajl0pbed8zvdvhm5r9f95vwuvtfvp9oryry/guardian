import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bef extends bfc {
    private static btp a = new btp();
    private final beh f;
    private atv g = atv.e();
    private String h;
    private String i;
    private String r;
    private beg s;
    private bdj t;
    private bdj u;
    private bdj v;

    public bef(beh var1, String var2) {
        this.f = var1;
        this.a(var2);
    }

    public String e() {
        return this.g.toString();
    }

    public void a(String var1) {
        this.g = atv.a(var1);
    }

    @Override
    public void t_() {
        this.n.clear();
        this.h = bxe.a("createWorld.customize.flat.title");
        this.i = bxe.a("createWorld.customize.flat.tile");
        this.r = bxe.a("createWorld.customize.flat.height");
        this.s = new beg(this);
        this.n.add(this.t = new bdj(2, this.l / 2 - 154, this.m - 52, 100, 20, bxe.a("createWorld.customize.flat.addLayer") + " (NYI)"));
        this.n.add(this.u = new bdj(3, this.l / 2 - 50, this.m - 52, 100, 20, bxe.a("createWorld.customize.flat.editLayer") + " (NYI)"));
        this.n.add(this.v = new bdj(4, this.l / 2 - 155, this.m - 52, 150, 20, bxe.a("createWorld.customize.flat.removeLayer")));
        this.n.add(new bdj(0, this.l / 2 - 155, this.m - 28, 150, 20, bxe.a("gui.done")));
        this.n.add(new bdj(5, this.l / 2 + 5, this.m - 52, 150, 20, bxe.a("createWorld.customize.presets")));
        this.n.add(new bdj(1, this.l / 2 + 5, this.m - 28, 150, 20, bxe.a("gui.cancel")));
        this.t.m = this.u.m = false;
        this.g.d();
        this.g();
    }

    @Override
    protected void a(bdj var1) {
        int var2 = this.g.c().size() - this.s.k - 1;
        if (var1.k == 1) {
            this.k.a(this.f);
        } else if (var1.k == 0) {
            this.f.a = this.e();
            this.k.a(this.f);
        } else if (var1.k == 5) {
            this.k.a(new bew(this));
        } else if (var1.k == 4 && this.i()) {
            this.g.c().remove(var2);
            this.s.k = Math.min(this.s.k, this.g.c().size() - 1);
        }

        this.g.d();
        this.g();
    }

    public void g() {
        boolean var1 = this.i();
        this.v.l = var1;
        this.u.l = var1;
        this.u.l = false;
        this.t.l = false;
    }

    private boolean i() {
        return this.s.k > -1 && this.s.k < this.g.c().size();
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.s.a(var1, var2, var3);
        this.a(this.q, this.h, this.l / 2, 8, 16777215);
        int var4 = this.l / 2 - 92 - 16;
        this.b(this.q, this.i, var4, 32, 16777215);
        this.b(this.q, this.r, var4 + 2 + 213 - this.q.a(this.r), 32, 16777215);
        super.a(var1, var2, var3);
    }
}

