import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bev extends bfc {
    private int a;
    private int f;

    @Override
    public void t_() {
        this.a = 0;
        this.n.clear();
        byte var1 = -16;
        byte var2 = 98;
        this.n.add(new bdj(1, this.l / 2 - 100, this.m / 4 + 120 + var1, bxe.a("menu.returnToMenu")));
        if (!this.k.F()) {
            ((bdj)this.n.get(0)).j = bxe.a("menu.disconnect");
        }

        this.n.add(new bdj(4, this.l / 2 - 100, this.m / 4 + 24 + var1, bxe.a("menu.returnToGame")));
        this.n.add(new bdj(0, this.l / 2 - 100, this.m / 4 + 96 + var1, 98, 20, bxe.a("menu.options")));
        bdj var3;
        this.n.add(var3 = new bdj(7, this.l / 2 + 2, this.m / 4 + 96 + var1, 98, 20, bxe.a("menu.shareToLan")));
        this.n.add(new bdj(5, this.l / 2 - 100, this.m / 4 + 48 + var1, 98, 20, bxe.a("gui.achievements")));
        this.n.add(new bdj(6, this.l / 2 + 2, this.m / 4 + 48 + var1, 98, 20, bxe.a("gui.stats")));
        var3.l = this.k.G() && !this.k.H().a();
    }

    @Override
    protected void a(bdj var1) {
        switch (var1.k) {
            case 0:
                this.k.a(new bes(this, this.k.u));
                break;
            case 1:
                var1.l = false;
                this.k.f.G();
                this.k.a((bmw)null);
                this.k.a(new bfn());
            case 2:
            case 3:
            default:
                break;
            case 4:
                this.k.a((bfc)null);
                this.k.l();
                break;
            case 5:
                this.k.a(new bfs(this, this.k.h.r()));
                break;
            case 6:
                this.k.a(new bft(this, this.k.h.r()));
                break;
            case 7:
                this.k.a(new bff(this));
        }
    }

    @Override
    public void c() {
        super.c();
        this.f++;
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.a(this.q, bxe.a("menu.game"), this.l / 2, 40, 16777215);
        super.a(var1, var2, var3);
    }
}

