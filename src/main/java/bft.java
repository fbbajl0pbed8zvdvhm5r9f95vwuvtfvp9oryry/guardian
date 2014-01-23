import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bft extends bfc implements bgb {
    private static btp g = new btp();
    protected bfc a;
    protected String f = "Select world";
    private bfw h;
    private bfx i;
    private bfu r;
    private bfz s;
    private ph t;
    private bdw u;
    private boolean v = true;

    public bft(bfc var1, ph var2) {
        this.a = var1;
        this.t = var2;
    }

    @Override
    public void t_() {
        this.f = bxe.a("gui.stats");
        this.k.v().a(new jf(jg.b));
    }

    public void h() {
        this.n.add(new bdj(0, this.l / 2 + 4, this.m - 28, 150, 20, bxe.a("gui.done")));
        this.n.add(new bdj(1, this.l / 2 - 160, this.m - 52, 80, 20, bxe.a("stat.generalButton")));
        bdj var1;
        this.n.add(var1 = new bdj(2, this.l / 2 - 80, this.m - 52, 80, 20, bxe.a("stat.blocksButton")));
        bdj var2;
        this.n.add(var2 = new bdj(3, this.l / 2, this.m - 52, 80, 20, bxe.a("stat.itemsButton")));
        bdj var3;
        this.n.add(var3 = new bdj(4, this.l / 2 + 80, this.m - 52, 80, 20, bxe.a("stat.mobsButton")));
        if (this.r.b() == 0) {
            var1.l = false;
        }

        if (this.i.b() == 0) {
            var2.l = false;
        }

        if (this.s.b() == 0) {
            var3.l = false;
        }
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 0) {
                this.k.a(this.a);
            } else if (var1.k == 1) {
                this.u = this.h;
            } else if (var1.k == 3) {
                this.u = this.i;
            } else if (var1.k == 2) {
                this.u = this.r;
            } else if (var1.k == 4) {
                this.u = this.s;
            } else {
                this.u.a(var1);
            }
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        if (this.v) {
            this.s_();
            this.a(this.q, bxe.a("multiplayer.downloadingStats"), this.l / 2, this.m / 2, 16777215);
            this.a(this.q, b_[(int)(bby.K() / 150L % b_.length)], this.l / 2, this.m / 2 + this.q.a * 2, 16777215);
        } else {
            this.u.a(var1, var2, var3);
            this.a(this.q, this.f, this.l / 2, 20, 16777215);
            super.a(var1, var2, var3);
        }
    }

    @Override
    public void g() {
        if (this.v) {
            this.h = new bfw(this);
            this.h.d(1, 1);
            this.i = new bfx(this);
            this.i.d(1, 1);
            this.r = new bfu(this);
            this.r.d(1, 1);
            this.s = new bfz(this);
            this.s.d(1, 1);
            this.u = this.h;
            this.h();
            this.v = false;
        }
    }

    @Override
    public boolean f() {
        return !this.v;
    }

    private void a(int var1, int var2, adm var3) {
        this.b(var1 + 1, var2 + 1);
        GL11.glEnable(32826);
        bbw.c();
        g.a(this.q, this.k.P(), new ado(var3, 1, 0), var1 + 2, var2 + 2);
        bbw.a();
        GL11.glDisable(32826);
    }

    private void b(int var1, int var2) {
        this.c(var1, var2, 0, 0);
    }

    private void c(int var1, int var2, int var3, int var4) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.k.P().a(c);
        float var5 = 0.0078125F;
        float var6 = 0.0078125F;
        byte var7 = 18;
        byte var8 = 18;
        bpw var9 = bpw.a;
        var9.b();
        var9.a(var1 + 0, var2 + 18, this.e, (var3 + 0) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var9.a(var1 + 18, var2 + 18, this.e, (var3 + 18) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var9.a(var1 + 18, var2 + 0, this.e, (var3 + 18) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var9.a(var1 + 0, var2 + 0, this.e, (var3 + 0) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var9.a();
    }
}

