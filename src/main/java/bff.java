import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bff extends bfc {
    private final bfc a;
    private bdj f;
    private bdj g;
    private String h = "survival";
    private boolean i;

    public bff(bfc var1) {
        this.a = var1;
    }

    @Override
    public void t_() {
        this.n.clear();
        this.n.add(new bdj(101, this.l / 2 - 155, this.m - 28, 150, 20, bxe.a("lanServer.start")));
        this.n.add(new bdj(102, this.l / 2 + 5, this.m - 28, 150, 20, bxe.a("gui.cancel")));
        this.n.add(this.g = new bdj(104, this.l / 2 - 155, 100, 150, 20, bxe.a("selectWorld.gameMode")));
        this.n.add(this.f = new bdj(103, this.l / 2 + 5, 100, 150, 20, bxe.a("selectWorld.allowCommands")));
        this.g();
    }

    private void g() {
        this.g.j = bxe.a("selectWorld.gameMode") + " " + bxe.a("selectWorld.gameMode." + this.h);
        this.f.j = bxe.a("selectWorld.allowCommands") + " ";
        if (this.i) {
            this.f.j = this.f.j + bxe.a("options.on");
        } else {
            this.f.j = this.f.j + bxe.a("options.off");
        }
    }

    @Override
    protected void a(bdj var1) {
        if (var1.k == 102) {
            this.k.a(this.a);
        } else if (var1.k == 104) {
            if (this.h.equals("survival")) {
                this.h = "creative";
            } else if (this.h.equals("creative")) {
                this.h = "adventure";
            } else {
                this.h = "survival";
            }

            this.g();
        } else if (var1.k == 103) {
            this.i = !this.i;
            this.g();
        } else if (var1.k == 101) {
            this.k.a((bfc)null);
            String var2 = this.k.H().a(ahv.a(this.h), this.i);
            fq var3;
            if (var2 != null) {
                var3 = new gd("commands.publish.started", var2);
            } else {
                var3 = new gc("commands.publish.failed");
            }

            this.k.r.b().a(var3);
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.a(this.q, bxe.a("lanServer.title"), this.l / 2, 50, 16777215);
        this.a(this.q, bxe.a("lanServer.otherPlayers"), this.l / 2, 82, 16777215);
        super.a(var1, var2, var3);
    }
}

